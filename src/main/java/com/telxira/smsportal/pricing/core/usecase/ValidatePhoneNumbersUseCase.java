package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.meta.core.model.DictionaryDialCode;
import com.telxira.smsportal.meta.core.require.DictionaryDialCodesRepository;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.pricing.adapter.inbound.rest.ContactsValidationRequest;
import com.telxira.smsportal.pricing.core.ValidatedPhoneNumbers;
import com.telxira.smsportal.pricing.core.model.BannedCountry;
import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.Pricing;
import com.telxira.smsportal.pricing.core.model.RetrieveAllBannedCountriesQuery;
import com.telxira.smsportal.pricing.core.port.outbound.BannedCountryRepository;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import com.telxira.smsportal.pricing.core.service.DialCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import reactor.core.publisher.Mono;

import javax.security.auth.login.AccountNotFoundException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Validated
@RequiredArgsConstructor
public class ValidatePhoneNumbersUseCase {

    private static final String UNKNOWN = "Unknown";

    private final PricingRepository pricingRepository;
    private final DialCodeService dialCodeService;
    private final DictionaryDialCodesRepository dicDialCodesRepository;
    private final BannedCountryRepository bannedCountryRepository;
    private final MetaAccountRepository metaAccountRepository;

    public Mono<ValidatedPhoneNumbers> validate(String businessAccountId, ContactsValidationRequest request) {
        if (metaAccountRepository.findByBusinessAccountId(businessAccountId).isEmpty()) {
            return Mono.error(new AccountNotFoundException("Account not found"));
        }
        List<DictionaryDialCode> dictionaryDialCodes = dicDialCodesRepository.findAll();
        List<Pricing> activePricingList = pricingRepository.findActiveForBusinessAccountId(businessAccountId);
        List<String> missingPricingNumbers = new ArrayList<>();
        Set<String> missingCountryNames = new LinkedHashSet<>();
        List<String> mobilePhones = extractMobilePhones(request);

        Map<Integer, List<Pricing>> pricingByCountry = activePricingList.stream()
                .collect(Collectors.groupingBy(pricing -> pricing.getCountry().callingCode()));
        if (activePricingList.isEmpty()) {
            return buildValidatedPhoneNumbers(mobilePhones, dictionaryDialCodes);
        }

        Set<Country> bannedCountries =
                bannedCountryRepository.findAll(new RetrieveAllBannedCountriesQuery(businessAccountId))
                        .stream()
                        .map(BannedCountry::getCountry)
                        .collect(Collectors.toSet());

        mobilePhones
                .forEach(msisdn -> {
                    DictionaryDialCode ddc = dialCodeService.findDialCodeFromPhoneNumber(msisdn, dictionaryDialCodes);
                    int dialCode = Integer.parseInt(ddc.getDialCode());
                    if (pricingByCountry.containsKey(dialCode)) {
                        if (isPricingBanned(pricingByCountry.get(dialCode), bannedCountries)) {
                            missingPricingNumbers.add(msisdn);
                            missingCountryNames.add(!ddc.getCode().isEmpty() ? ddc.getName() : UNKNOWN);
                        }
                    } else {
                        missingPricingNumbers.add(msisdn);
                        missingCountryNames.add(!ddc.getCode().isEmpty() ? ddc.getName() : UNKNOWN);
                    }
                });
        return Mono.just(new ValidatedPhoneNumbers(missingPricingNumbers.size(), new ArrayList<>(missingCountryNames)));
    }

    private static List<String> extractMobilePhones(ContactsValidationRequest request) {
        return request.contacts()
                .stream()
                .map(ContactsValidationRequest.ContactDto::mobilePhone)
                .toList();
    }

    private boolean isPricingBanned(List<Pricing> pricings, Set<Country> bannedCountries) {
        return pricings.stream().anyMatch(pricing -> bannedCountries.contains(pricing.getCountry()));
    }

    private Mono<ValidatedPhoneNumbers> buildValidatedPhoneNumbers(List<String> mobilePhones,
                                                                   List<DictionaryDialCode> dictionaryDialCodes) {
        Set<String> missingCountryNames = new LinkedHashSet<>();
        mobilePhones.forEach(msisdn -> {
            DictionaryDialCode ddc = dialCodeService.findDialCodeFromPhoneNumber(msisdn, dictionaryDialCodes);
            missingCountryNames.add(!ddc.getCode().isEmpty() ? ddc.getName() : UNKNOWN);
        });
        return Mono.just(new ValidatedPhoneNumbers(mobilePhones.size(), new ArrayList<>(missingCountryNames)));
    }

}
