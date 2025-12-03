package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.meta.core.model.DictionaryDialCode;
import com.telxira.smsportal.meta.core.require.DictionaryDialCodesRepository;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.PricingListDto;
import com.telxira.smsportal.pricing.core.model.*;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import com.telxira.smsportal.pricing.core.port.outbound.PricingTierRangeRepository;
import com.telxira.smsportal.pricing.core.service.PricingTierBuilder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import javax.security.auth.login.AccountNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@Validated
@RequiredArgsConstructor
public class SetupPricingUseCase {

    private final PricingRepository pricingRepository;
    private final MetaAccountRepository metaAccountRepository;
    private final DictionaryDialCodesRepository dicDialCodesRepository;
    private final PricingScheduleConflictDetectionService pricingScheduleConflictDetectionService;
    private final PricingTierRangeRepository pricingTierRangeRepository;
    private final AuthInterCountryUseCase authInterCountryUseCase;

    @Transactional
    public Mono<List<PricingListDto>> setupPricing(@Valid SetupPricingCommand cmd) {
        if (metaAccountRepository.findByBusinessAccountId(cmd.businessAccountId()).isEmpty()) {
            return Mono.error(new AccountNotFoundException("Account not found"));
        }
        List<Integer> callingCodes = getValidCallingCodes();

        List<PricingTierRange> tierRanges = cmd.tiers() != null
                ? getPricingTierRanges(cmd.tiers(), cmd.schedule().startDate(), cmd.schedule().endDate())
                : Collections.emptyList();

        Set<Country> fromTierRanges = tierRanges.stream()
                .map(PricingTierRange::getCountry)
                .collect(Collectors.toSet());

        Set<Country> fromCmd = new HashSet<>(cmd.countries());
        if ((cmd.tiers() != null && !cmd.tiers().isEmpty() && tierRanges.isEmpty()) || (!tierRanges.isEmpty() && !fromTierRanges.containsAll(fromCmd))) {
            Set<Integer> codesWithMissingRanges = fromCmd.stream()
                    .filter(country -> !fromTierRanges.contains(country))
                    .map(Country::callingCode)
                    .collect(Collectors.toSet());
            return Mono.error(new PricingTierRangeException("No tier ranges found for given period: from " + cmd.schedule().startDate() + " to " + cmd.schedule().endDate() +
                    " missing countries: " + codesWithMissingRanges));
        }
        return Flux.fromIterable(cmd.countries())
                .filter(country -> isValidCountry(country, callingCodes))
                .flatMap(country -> toPricing(country, cmd, tierRanges))
                .collectList()
                .flatMap(pricingList -> {
                    try {
                        verifyNoConflictingPricing(pricingList);
                    } catch (PricingAlreadyScheduledForGivenPeriodException e) {
                        return Mono.error(e);
                    }

                    List<PricingListDto> resultList = pricingRepository.saveAll(pricingList).stream()
                            .map(PricingListDto::from)
                            .toList();
                    return Mono.just(resultList);
                });
    }


    private List<PricingTierRange> getPricingTierRanges(@Valid Map<PricingTierCategory, List<PricingTierEntry>> tierEntries,
                                                        LocalDate startDate, LocalDate endDate) {
        Set<PricingTierCategory> categories = tierEntries.keySet();

        Set<String> names = tierEntries.values().stream()
                .flatMap(Collection::stream)
                .map(PricingTierEntry::name)
                .collect(Collectors.toSet());

        return pricingTierRangeRepository.findAllByNamesAndCategoriesForDates(names, categories, startDate, endDate);
    }

    private Mono<Pricing> toPricing(Country country, SetupPricingCommand cmd, List<PricingTierRange> tierRanges) {
        return checkIsCountryEligible(country)
                .map(isEligible -> {
                    Pricing pricing = Pricing.builder()
                            .country(country)
                            .businessAccountId(cmd.businessAccountId())
                            .price(isEligible ? cmd.price() : setPriceZeroForAuthInt(cmd.price()))
                            .schedule(cmd.schedule())
                            .build();

                    List<PricingTier> volumeTierPrices = PricingTierBuilder
                            .buildForSave(cmd.tiers(), tierRanges, pricing, isEligible);
                    pricing.setPricingTiers(volumeTierPrices);
                    return pricing;
                });
    }

    private List<Integer> getValidCallingCodes() {
        return dicDialCodesRepository.findAll()
                .stream()
                .map(DictionaryDialCode::getDialCode)
                .map(Integer::valueOf)
                .toList();
    }

    private void verifyNoConflictingPricing(List<Pricing> pricing) throws PricingAlreadyScheduledForGivenPeriodException {
        for (Pricing price : pricing) {
            boolean pricingOverlaps = pricingScheduleConflictDetectionService.isPricingScheduleConflicting(price);
            if (pricingOverlaps) {
                throw new PricingAlreadyScheduledForGivenPeriodException(
                        price.getCountry(), price.getBusinessAccountId());
            }
        }
    }

    private boolean isValidCountry(Country country, List<Integer> dictionaryDialCodes) {
        if (dictionaryDialCodes.contains(country.callingCode())) {
            return true;
        } else {
            log.error("Cannot find country with given calling_code: {}", country.callingCode());
            return false;
        }
    }

    private MessageCategoryDefaultPrice setPriceZeroForAuthInt(MessageCategoryDefaultPrice cmdPrice) {
        return new MessageCategoryDefaultPrice(
                cmdPrice.marketingPrice(),
                cmdPrice.utilityPrice(),
                cmdPrice.authenticationPrice(),
                BigDecimal.ZERO,
                cmdPrice.servicePrice());
    }

    private Mono<Boolean> checkIsCountryEligible(Country country) {
        return authInterCountryUseCase.findByCallingCodeAuthInterCountries(country.callingCode())
                .filter(authInterCountry -> authInterCountry.getCallingCode().equals(country.callingCode()))
                .map(authInterCountry -> true)
                .defaultIfEmpty(false)
                .onErrorReturn(false);
    }
}
