package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.meta.core.model.DictionaryDialCode;
import com.telxira.smsportal.meta.core.require.DictionaryDialCodesRepository;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.PricingListRowDto;
import com.telxira.smsportal.pricing.core.model.*;
import com.telxira.smsportal.pricing.core.port.outbound.BannedCountryRepository;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import javax.security.auth.login.AccountNotFoundException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class RetrievePricingWithMarkingBannedUseCase {

    private final PricingRepository pricingRepository;
    private final BannedCountryRepository bannedCountryRepository;
    private final DictionaryDialCodesRepository dictionaryDialCodesRepository;
    private final MetaAccountRepository metaAccountRepository;

    public Mono<List<PricingListRowDto>> retrievePricing(String businessAccountId) {
        if (metaAccountRepository.findByBusinessAccountId(businessAccountId).isEmpty()) {
            return Mono.error(new AccountNotFoundException("Account not found"));
        }
        Set<Country> bannedCountriesForBusinessAccountId = bannedCountryRepository.findAll(new RetrieveAllBannedCountriesQuery(businessAccountId))
                .stream().map(BannedCountry::getCountry)
                .collect(Collectors.toSet());

        List<DictionaryDialCode> dictionaryDialCodes = dictionaryDialCodesRepository.findAll();
        return Mono.fromCallable(() -> pricingRepository.findByBusinessAccountId(businessAccountId))
                .subscribeOn(Schedulers.boundedElastic())
                .map(list -> list.stream()
                        .map(price -> {
                            String countryName = retrieveCountryNameFromDialCode(price, dictionaryDialCodes);
                            return PricingListRowDto.from(price, countryName, bannedCountriesForBusinessAccountId.contains(price.getCountry()));
                        })
                        .toList());
    }

    public String retrieveCountryNameFromDialCode(Pricing price, List<DictionaryDialCode> dictionaryDialCodes) {
        return dictionaryDialCodes.stream()
                .filter(d -> String.valueOf(d.getDialCode()).equals(String.valueOf(price.getCountry().callingCode())))
                .map(DictionaryDialCode::getName)
                .distinct()
                .collect(Collectors.collectingAndThen(
                        Collectors.joining("/"),
                        name -> name.isEmpty() ? "Unknown" : name
                ));
    }

}
