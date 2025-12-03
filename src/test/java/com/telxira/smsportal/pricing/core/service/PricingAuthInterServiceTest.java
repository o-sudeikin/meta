package com.telxira.smsportal.pricing.core.service;

import com.telxira.smsportal.meta.core.model.AuthInterCountry;
import com.telxira.smsportal.meta.core.require.AuthInterCountryRepository;
import com.telxira.smsportal.pricing.core.model.ConversationCategoryPrice;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PricingAuthInterServiceTest {

    @Mock
    private AuthInterCountryRepository authInterCountryRepository;

    @InjectMocks
    private PricingAuthInterService pricingAuthInterService;

    private final ConversationCategoryPrice originalPrice = new ConversationCategoryPrice(
            BigDecimal.valueOf(1.0),
            BigDecimal.valueOf(2.0),
            BigDecimal.valueOf(3.0),
            BigDecimal.valueOf(4.0),
            BigDecimal.valueOf(5.0)
    );
    private final List<Integer> authInternationalCountries = Arrays.asList(1, 44, 91);

    @Test
    void testGetAuthInternationalCountriesShouldReturnListOfCallingCodes() {
        List<AuthInterCountry> authInterCountries = Arrays.asList(
                new AuthInterCountry(1, "Test", false),
                new AuthInterCountry(44, "Test", false),
                new AuthInterCountry(91, "Test", false)
        );
        when(authInterCountryRepository.findAll()).thenReturn(authInterCountries);
        List<Integer> result = pricingAuthInterService.getAuthInternationalCountries();
        assertEquals(3, result.size());
        assertTrue(result.containsAll(Arrays.asList(1, 44, 91)));
        verify(authInterCountryRepository, times(1)).findAll();
    }

    @Test
    void testGetAuthInternationalCountriesWhenNoCountriesAvailableShouldReturnEmptyList() {
        when(authInterCountryRepository.findAll()).thenReturn(Collections.emptyList());
        List<Integer> result = pricingAuthInterService.getAuthInternationalCountries();
        assertTrue(result.isEmpty());
        verify(authInterCountryRepository, times(1)).findAll();
    }

    @Test
    void processAuthInternationalPriceWhenCountryIsSupportedShouldReturnOriginalPrice() {
        Integer callingCode = 44;
        ConversationCategoryPrice result = pricingAuthInterService.processAuthInternationalPrice(
                callingCode, originalPrice, authInternationalCountries);
        assertSame(originalPrice, result);
        assertEquals(BigDecimal.valueOf(4.0), result.authInternationalPrice());
    }

    @Test
    void processAuthInternationalPriceWhenCountryIsNotSupportedShouldReturnPriceWithNullAuthInternational() {
        Integer callingCode = 33;
        ConversationCategoryPrice result = pricingAuthInterService.processAuthInternationalPrice(
                callingCode, originalPrice, authInternationalCountries);

        assertNotSame(originalPrice, result);
        assertEquals(originalPrice.marketingPrice(), result.marketingPrice());
        assertEquals(originalPrice.utilityPrice(), result.utilityPrice());
        assertEquals(originalPrice.authenticationPrice(), result.authenticationPrice());
        assertNull(result.authInternationalPrice());
        assertEquals(originalPrice.servicePrice(), result.servicePrice());
    }

}
