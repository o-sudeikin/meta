package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.pricing.core.model.*;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import com.telxira.smsportal.pricing.core.port.outbound.PricingTierRangeRepository;
import com.telxira.smsportal.pricing.core.service.PricingTierBuilder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import reactor.core.publisher.Mono;

import javax.security.auth.login.AccountNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Validated
@RequiredArgsConstructor
public class ModifyPricingUseCase {

    private final PersistPriceUseCase persistPriceUseCase;
    private final PricingRepository pricingRepository;
    private final MetaAccountRepository metaAccountRepository;
    private final PricingTierRangeRepository pricingTierRangeRepository;
    private final AuthInterCountryUseCase authInterCountryUseCase;

    @Transactional
    public Mono<Void> modifyPricing(String businessAccountId, @Valid UpdatePricingCommand cmd) {
        return Mono.defer(() -> {
            if (metaAccountRepository.findByBusinessAccountId(businessAccountId).isEmpty()) {
                return Mono.error(new AccountNotFoundException("Account not found"));
            }

            return Mono.fromCallable(() -> getPricing(cmd.id()))
                    .flatMap(currentPrice ->
                            checkIsCountryEligible(currentPrice.getCountry())
                                    .flatMap(isEligible -> {
                                        if (!isPriceForFuturePeriod(currentPrice)) {
                                            return Mono.error(new UnmodifiablePriceException());
                                        }

                                        currentPrice.setPrice(isEligible ? cmd.price() : setPrice(cmd.price()));
                                        currentPrice.setSchedule(cmd.schedule() != null ? cmd.schedule() : currentPrice.getSchedule());
                                        currentPrice.setUpdateReason(cmd.updateReason());

                                        updateVolumeTiers(currentPrice, cmd.tiers(), isEligible);

                                        return Mono.fromRunnable(() -> persistPriceUseCase.save(currentPrice));
                                    })
                    );
        });
    }

    private MessageCategoryDefaultPrice setPrice(MessageCategoryDefaultPrice cmdPrice) {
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

    private void updateVolumeTiers(Pricing pricing, Map<PricingTierCategory, List<PricingTierEntry>> tierEntries, boolean isEligible) {
        if (tierEntries == null || tierEntries.isEmpty()) {
            return;
        }
        List<PricingTierRange> tierRanges = getPricingTierRanges(tierEntries, pricing.getCountry().callingCode());

        List<PricingTier> existingTiers = pricing.getPricingTiers();
        List<PricingTier> updatedPricingTiers = PricingTierBuilder.buildForUpdate(pricing, tierEntries, existingTiers, tierRanges);
        pricing.setPricingTiers(new ArrayList<>(updatedPricingTiers));
    }

    private List<PricingTierRange> getPricingTierRanges(@Valid Map<PricingTierCategory, List<PricingTierEntry>> tierEntries, Integer callingCode) {
        if (tierEntries == null || tierEntries.isEmpty()) {
            return Collections.emptyList();
        }
        Set<PricingTierCategory> categories = tierEntries.keySet();

        Set<String> names = tierEntries.values().stream()
                .flatMap(Collection::stream)
                .map(PricingTierEntry::name)
                .collect(Collectors.toSet());

        return pricingTierRangeRepository.findAllActiveByNamesCategoriesCallingCode(names, categories, callingCode);
    }

    private static boolean isPriceForFuturePeriod(Pricing currentPrice) {
        return currentPrice.getSchedule().startDate().isAfter(LocalDate.now());
    }

    private Pricing getPricing(Long id) {
        return pricingRepository.findById(id).orElseThrow(() -> new PricingNotFoundException(id));
    }

}
