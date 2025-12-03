package com.telxira.smsportal.pricing.core.service;

import com.telxira.smsportal.meta.core.model.AuthInterCountry;
import com.telxira.smsportal.meta.core.require.AuthInterCountryRepository;
import com.telxira.smsportal.pricing.core.model.ConversationCategoryPrice;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PricingAuthInterService {

    private final AuthInterCountryRepository authInterCountryRepository;

    public ConversationCategoryPrice processAuthInternationalPrice(Integer callingCode,
                                                                   ConversationCategoryPrice originalPrice,
                                                                   List<Integer> authInternationalCountries) {

        if (!authInternationalCountries.contains(callingCode)) {
            log.info("Authentication international pricing not applying to country with calling code: {}", callingCode);
            return new ConversationCategoryPrice(
                    originalPrice.marketingPrice(),
                    originalPrice.utilityPrice(),
                    originalPrice.authenticationPrice(),
                    null,
                    originalPrice.servicePrice()
            );
        }
        return originalPrice;
    }

    public List<Integer> getAuthInternationalCountries() {
        return authInterCountryRepository.findAll()
                .stream()
                .map(AuthInterCountry::getCallingCode)
                .toList();
    }

}
