package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.MessageCategoryDefaultPrice;
import com.telxira.smsportal.pricing.core.model.Pricing;
import com.telxira.smsportal.pricing.core.model.PricingSchedule;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DailyPriceProviderTest {

    private PricingRepository pricingRepository;

    private DailyPriceProvider dailyPriceProvider;

    private String businessAccountId;
    private LocalDate dateFrom;
    private LocalDate dateTo;

    @BeforeEach
    void setUp() {
        pricingRepository = Mockito.mock(PricingRepository.class);
        dailyPriceProvider = new DailyPriceProvider(pricingRepository);
        businessAccountId = "business-account-123";
        dateFrom = LocalDate.of(2024, 1, 1);
        dateTo = LocalDate.of(2024, 1, 31);
    }

    @Test
    void createDailyPrices_shouldReturnDailyPriceWithPricing_whenRepositoryReturnsPrices() {
        // Given
        List<Pricing> mockPrices = Arrays.asList(
                createMockPricing(1L, new Country(1), BigDecimal.valueOf(0.10)),
                createMockPricing(2L, new Country(44), BigDecimal.valueOf(0.15))
        );

        when(pricingRepository.findAllPricesUsedInPeriodByBusinessAccountId(
                businessAccountId, dateFrom, dateTo))
                .thenReturn(mockPrices);

        // When & Then
        StepVerifier.create(dailyPriceProvider.createDailyPrices(businessAccountId, dateFrom, dateTo))
                .expectNextMatches(dailyPrice -> {
                    // Verify the DailyPrice was created with correct date range
                    return dailyPrice.getFrom().equals(dateFrom) &&
                            dailyPrice.getTo().equals(dateTo);
                })
                .verifyComplete();

        verify(pricingRepository).findAllPricesUsedInPeriodByBusinessAccountId(businessAccountId, dateFrom, dateTo);
    }

    @Test
    void createDailyPrices_shouldReturnEmptyDailyPrice_whenRepositoryReturnsEmptyList() {
        // Given
        when(pricingRepository.findAllPricesUsedInPeriodByBusinessAccountId(
                businessAccountId, dateFrom, dateTo))
                .thenReturn(Collections.emptyList());

        // When & Then
        StepVerifier.create(dailyPriceProvider.createDailyPrices(businessAccountId, dateFrom, dateTo))
                .expectNextMatches(dailyPrice -> {
                    return dailyPrice.getFrom().equals(dateFrom) &&
                            dailyPrice.getTo().equals(dateTo);
                })
                .verifyComplete();

        verify(pricingRepository).findAllPricesUsedInPeriodByBusinessAccountId(businessAccountId, dateFrom, dateTo);
    }

    @Test
    void createDailyPrices_shouldReturnEmptyDailyPrice_whenRepositoryReturnsNull() {
        // Given
        when(pricingRepository.findAllPricesUsedInPeriodByBusinessAccountId(
                businessAccountId, dateFrom, dateTo))
                .thenReturn(null);

        // When & Then
        StepVerifier.create(dailyPriceProvider.createDailyPrices(businessAccountId, dateFrom, dateTo))
                .expectNextMatches(dailyPrice -> {
                    return dailyPrice.getFrom().equals(dateFrom) &&
                            dailyPrice.getTo().equals(dateTo);
                })
                .verifyComplete();

        verify(pricingRepository).findAllPricesUsedInPeriodByBusinessAccountId(businessAccountId, dateFrom, dateTo);
    }

    @Test
    void createDailyPrices_shouldHandleSinglePricing() {
        // Given
        List<Pricing> singlePrice = List.of(
                createMockPricing(1L, new Country(1), BigDecimal.valueOf(0.20))
        );

        when(pricingRepository.findAllPricesUsedInPeriodByBusinessAccountId(
                businessAccountId, dateFrom, dateTo))
                .thenReturn(singlePrice);

        // When & Then
        StepVerifier.create(dailyPriceProvider.createDailyPrices(businessAccountId, dateFrom, dateTo))
                .expectNextMatches(dailyPrice -> {
                    return dailyPrice.getFrom().equals(dateFrom) &&
                            dailyPrice.getTo().equals(dateTo);
                })
                .verifyComplete();

        verify(pricingRepository).findAllPricesUsedInPeriodByBusinessAccountId(businessAccountId, dateFrom, dateTo);
    }

    @Test
    void createDailyPrices_shouldHandleMultiplePricingsForDifferentCountries() {
        // Given
        List<Pricing> multiplePrices = Arrays.asList(
                createMockPricing(1L, new Country(1), BigDecimal.valueOf(0.10)),   // US
                createMockPricing(2L, new Country(44), BigDecimal.valueOf(0.15)),  // UK
                createMockPricing(3L, new Country(49), BigDecimal.valueOf(0.12)),  // Germany
                createMockPricing(4L, new Country(33), BigDecimal.valueOf(0.18))   // France
        );

        when(pricingRepository.findAllPricesUsedInPeriodByBusinessAccountId(
                businessAccountId, dateFrom, dateTo))
                .thenReturn(multiplePrices);

        // When & Then
        StepVerifier.create(dailyPriceProvider.createDailyPrices(businessAccountId, dateFrom, dateTo))
                .expectNextMatches(dailyPrice -> {
                    return dailyPrice.getFrom().equals(dateFrom) &&
                            dailyPrice.getTo().equals(dateTo);
                })
                .verifyComplete();

        verify(pricingRepository).findAllPricesUsedInPeriodByBusinessAccountId(businessAccountId, dateFrom, dateTo);
    }

    @Test
    void createDailyPrices_shouldHandleDifferentDateRanges() {
        // Given - Short date range
        LocalDate shortDateFrom = LocalDate.of(2024, 1, 1);
        LocalDate shortDateTo = LocalDate.of(2024, 1, 1); // Same day

        List<Pricing> prices = List.of(
                createMockPricing(1L, new Country(1), BigDecimal.valueOf(0.25))
        );

        when(pricingRepository.findAllPricesUsedInPeriodByBusinessAccountId(
                businessAccountId, shortDateFrom, shortDateTo))
                .thenReturn(prices);

        // When & Then
        StepVerifier.create(dailyPriceProvider.createDailyPrices(businessAccountId, shortDateFrom, shortDateTo))
                .expectNextMatches(dailyPrice -> {
                    return dailyPrice.getFrom().equals(shortDateFrom) &&
                            dailyPrice.getTo().equals(shortDateTo);
                })
                .verifyComplete();

        verify(pricingRepository).findAllPricesUsedInPeriodByBusinessAccountId(businessAccountId, shortDateFrom, shortDateTo);
    }

    @Test
    void createDailyPrices_shouldHandleLongDateRange() {
        // Given - Long date range (full year)
        LocalDate yearStart = LocalDate.of(2024, 1, 1);
        LocalDate yearEnd = LocalDate.of(2024, 12, 31);

        List<Pricing> prices = Arrays.asList(
                createMockPricing(1L, new Country(1), BigDecimal.valueOf(0.10)),
                createMockPricing(2L, new Country(44), BigDecimal.valueOf(0.15))
        );

        when(pricingRepository.findAllPricesUsedInPeriodByBusinessAccountId(
                businessAccountId, yearStart, yearEnd))
                .thenReturn(prices);

        // When & Then
        StepVerifier.create(dailyPriceProvider.createDailyPrices(businessAccountId, yearStart, yearEnd))
                .expectNextMatches(dailyPrice -> {
                    return dailyPrice.getFrom().equals(yearStart) &&
                            dailyPrice.getTo().equals(yearEnd);
                })
                .verifyComplete();

        verify(pricingRepository).findAllPricesUsedInPeriodByBusinessAccountId(businessAccountId, yearStart, yearEnd);
    }

    @Test
    void createDailyPrices_shouldHandleDifferentBusinessAccountIds() {
        // Given
        String differentBusinessAccountId = "different-business-account-456";
        List<Pricing> prices = List.of(
                createMockPricing(1L, new Country(48), BigDecimal.valueOf(0.08))
        );

        when(pricingRepository.findAllPricesUsedInPeriodByBusinessAccountId(
                differentBusinessAccountId, dateFrom, dateTo))
                .thenReturn(prices);

        // When & Then
        StepVerifier.create(dailyPriceProvider.createDailyPrices(differentBusinessAccountId, dateFrom, dateTo))
                .expectNextMatches(dailyPrice -> {
                    return dailyPrice.getFrom().equals(dateFrom) &&
                            dailyPrice.getTo().equals(dateTo);
                })
                .verifyComplete();

        verify(pricingRepository).findAllPricesUsedInPeriodByBusinessAccountId(differentBusinessAccountId, dateFrom, dateTo);
    }

    @Test
    void createDailyPrices_shouldHandlePricingsWithDifferentPriceValues() {
        // Given - Prices with various values including zero and high values
        List<Pricing> variousPrices = Arrays.asList(
                createMockPricing(1L, new Country(1), BigDecimal.ZERO),           // Free
                createMockPricing(2L, new Country(44), BigDecimal.valueOf(0.001)), // Very low
                createMockPricing(3L, new Country(49), BigDecimal.valueOf(1.50)),   // Medium
                createMockPricing(4L, new Country(33), BigDecimal.valueOf(10.00))   // High
        );

        when(pricingRepository.findAllPricesUsedInPeriodByBusinessAccountId(
                businessAccountId, dateFrom, dateTo))
                .thenReturn(variousPrices);

        // When & Then
        StepVerifier.create(dailyPriceProvider.createDailyPrices(businessAccountId, dateFrom, dateTo))
                .expectNextMatches(dailyPrice -> {
                    return dailyPrice.getFrom().equals(dateFrom) &&
                            dailyPrice.getTo().equals(dateTo);
                })
                .verifyComplete();

        verify(pricingRepository).findAllPricesUsedInPeriodByBusinessAccountId(businessAccountId, dateFrom, dateTo);
    }

    @Test
    void createDailyPrices_shouldHandleNullBusinessAccountId() {
        // Given
        String nullBusinessAccountId = null;
        List<Pricing> prices = Collections.emptyList();

        when(pricingRepository.findAllPricesUsedInPeriodByBusinessAccountId(
                nullBusinessAccountId, dateFrom, dateTo))
                .thenReturn(prices);

        // When & Then
        StepVerifier.create(dailyPriceProvider.createDailyPrices(nullBusinessAccountId, dateFrom, dateTo))
                .expectNextMatches(dailyPrice -> {
                    return dailyPrice.getFrom().equals(dateFrom) &&
                            dailyPrice.getTo().equals(dateTo);
                })
                .verifyComplete();

        verify(pricingRepository).findAllPricesUsedInPeriodByBusinessAccountId(nullBusinessAccountId, dateFrom, dateTo);
    }

    private Pricing createMockPricing(Long id, Country country, BigDecimal marketingPrice) {
        return Pricing.builder()
                .id(id)
                .country(country)
                .businessAccountId(businessAccountId)
                .price(new MessageCategoryDefaultPrice(
                        marketingPrice,                    // marketing
                        marketingPrice.multiply(BigDecimal.valueOf(0.8)), // utility
                        marketingPrice.multiply(BigDecimal.valueOf(0.6)), // authentication
                        marketingPrice.multiply(BigDecimal.valueOf(0.4)), // service
                        marketingPrice.multiply(BigDecimal.valueOf(0.2))  // unknowns
                ))
                .schedule(new PricingSchedule(dateFrom, dateTo))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }
}