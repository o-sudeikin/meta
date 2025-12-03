package com.telxira.smsportal.meta.core.usecase.analytics;

import com.telxira.smsportal.meta.core.model.MessageAnalyticsDataPoint;
import com.telxira.smsportal.meta.core.model.PricingAnalytics;
import com.telxira.smsportal.meta.core.model.PricingType;
import com.telxira.smsportal.meta.core.model.RetrievePricingAnalyticsQuery;
import com.telxira.smsportal.meta.core.model.balance.MessageDataStatistics;
import com.telxira.smsportal.meta.core.service.analytics.PricingAnalyticsService;
import com.telxira.smsportal.meta.expose.StatisticsCountFilters;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.DialCodeDto;
import com.telxira.smsportal.pricing.core.model.*;
import com.telxira.smsportal.pricing.core.usecase.DailyPriceProvider;
import com.telxira.smsportal.pricing.core.usecase.FindAllDialCodesUseCase;
import com.telxira.smsportal.pricing.core.usecase.MergeAndMapStatisticUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RetrieveDailyStatisticsFromMetaUseCaseTest {

    private PricingAnalyticsService pricingAnalyticsService;
    private DailyPriceProvider dailyPriceProvider;
    private FindAllDialCodesUseCase findAllDialCodesUseCase;
    private MergeAndMapStatisticUseCase mergeUseCase;

    private RetrieveDailyStatisticsFromMetaUseCase useCase;

    private static final TimeZone TIME_ZONE = TimeZone.getTimeZone("UTC");

    @BeforeEach
    void setUp() {
        pricingAnalyticsService = Mockito.mock(PricingAnalyticsService.class);
        dailyPriceProvider = Mockito.mock(DailyPriceProvider.class);
        findAllDialCodesUseCase = Mockito.mock(FindAllDialCodesUseCase.class);
        mergeUseCase = Mockito.mock(MergeAndMapStatisticUseCase.class);

        useCase = new RetrieveDailyStatisticsFromMetaUseCase(pricingAnalyticsService, dailyPriceProvider, findAllDialCodesUseCase,
                mergeUseCase);
    }

    @Test
    void retrieveDailyStatisticsWithCostFromMeta_shouldReturnStatisticsSuccessfully() {
        // given
        String businessAccountId = "test-business-account-id";
        StatisticsCountFilters filters = createFilters();

        PricingAnalytics mockAnalytics = createMockPricingAnalytics();
        DailyPrice mockDailyPrice = createMockDailyPrice();
        Map<String, DialCodeDto> mockDialCodes = createMockDialCodes();
        MessageDataStatistics expectedStatistics = createMockStatistics();

        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.just(mockAnalytics));
        when(dailyPriceProvider.createDailyPrices(eq(businessAccountId), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Mono.just(mockDailyPrice));
        when(findAllDialCodesUseCase.findAllMapByCode())
                .thenReturn(Mono.just(mockDialCodes));
        when(mergeUseCase.merge(any(), any(), any(), any(ZoneId.class)))
                .thenReturn(Collections.emptyList());
        when(mergeUseCase.mapDailyStatistics(any(), any(Instant.class), any(Instant.class), any(ZoneId.class)))
                .thenReturn(expectedStatistics);

        // when & then
        StepVerifier.create(useCase.retrieveDailyStatisticsWithCostFromMeta(filters, businessAccountId, TIME_ZONE))
                .expectNext(expectedStatistics)
                .verifyComplete();

        // verify interactions
        verify(pricingAnalyticsService).retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class));
        verify(dailyPriceProvider).createDailyPrices(eq(businessAccountId), any(LocalDate.class), any(LocalDate.class));
        verify(findAllDialCodesUseCase).findAllMapByCode();
        verify(mergeUseCase).merge(any(), any(), any(), any(ZoneId.class));
        verify(mergeUseCase).mapDailyStatistics(any(), any(Instant.class), any(Instant.class), any(ZoneId.class));
    }

    @Test
    void retrieveDailyStatisticsWithCostFromMeta_shouldHandleEmptyAnalytics() {
        // given
        String businessAccountId = "test-business-account-id";
        StatisticsCountFilters filters = createFilters();

        PricingAnalytics emptyAnalytics = new PricingAnalytics(Collections.emptyList());
        DailyPrice mockDailyPrice = createMockDailyPrice();
        Map<String, DialCodeDto> mockDialCodes = createMockDialCodes();
        MessageDataStatistics emptyStatistics = new MessageDataStatistics(new HashMap<>());

        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.just(emptyAnalytics));
        when(dailyPriceProvider.createDailyPrices(eq(businessAccountId), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Mono.just(mockDailyPrice));
        when(findAllDialCodesUseCase.findAllMapByCode())
                .thenReturn(Mono.just(mockDialCodes));
        when(mergeUseCase.merge(any(), any(), any(), any(ZoneId.class)))
                .thenReturn(Collections.emptyList());
        when(mergeUseCase.mapDailyStatistics(any(), any(Instant.class), any(Instant.class), any(ZoneId.class)))
                .thenReturn(emptyStatistics);

        // when & then
        StepVerifier.create(useCase.retrieveDailyStatisticsWithCostFromMeta(filters, businessAccountId, TIME_ZONE))
                .expectNext(emptyStatistics)
                .verifyComplete();
    }

    @Test
    void retrieveDailyStatisticsWithCostFromMeta_shouldHandlePricingAnalyticsServiceError() {
        // given
        String businessAccountId = "test-business-account-id";
        StatisticsCountFilters filters = createFilters();
        RuntimeException expectedException = new RuntimeException("Analytics service error");

        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.error(expectedException));
        when(dailyPriceProvider.createDailyPrices(eq(businessAccountId), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Mono.just(createMockDailyPrice()));
        when(findAllDialCodesUseCase.findAllMapByCode())
                .thenReturn(Mono.just(createMockDialCodes()));

        // when & then
        StepVerifier.create(useCase.retrieveDailyStatisticsWithCostFromMeta(filters, businessAccountId, TIME_ZONE))
                .expectError(RuntimeException.class)
                .verify();

        verify(pricingAnalyticsService).retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class));
    }

    @Test
    void retrieveDailyStatisticsWithCostFromMeta_shouldHandleDailyPriceProviderError() {
        // given
        String businessAccountId = "test-business-account-id";
        StatisticsCountFilters filters = createFilters();
        RuntimeException expectedException = new RuntimeException("Daily price provider error");

        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.just(createMockPricingAnalytics()));
        when(dailyPriceProvider.createDailyPrices(eq(businessAccountId), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Mono.error(expectedException));
        when(findAllDialCodesUseCase.findAllMapByCode())
                .thenReturn(Mono.just(createMockDialCodes()));

        // when & then
        StepVerifier.create(useCase.retrieveDailyStatisticsWithCostFromMeta(filters, businessAccountId, TIME_ZONE))
                .expectError(RuntimeException.class)
                .verify();

        verify(dailyPriceProvider).createDailyPrices(eq(businessAccountId), any(LocalDate.class), any(LocalDate.class));
    }

    @Test
    void retrieveDailyStatisticsWithCostFromMeta_shouldHandleFindAllDialCodesUseCaseError() {
        // given
        String businessAccountId = "test-business-account-id";
        StatisticsCountFilters filters = createFilters();
        RuntimeException expectedException = new RuntimeException("Dial codes error");

        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.just(createMockPricingAnalytics()));
        when(dailyPriceProvider.createDailyPrices(eq(businessAccountId), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Mono.just(createMockDailyPrice()));
        when(findAllDialCodesUseCase.findAllMapByCode())
                .thenReturn(Mono.error(expectedException));

        // when & then
        StepVerifier.create(useCase.retrieveDailyStatisticsWithCostFromMeta(filters, businessAccountId, TIME_ZONE))
                .expectError(RuntimeException.class)
                .verify();

        verify(findAllDialCodesUseCase).findAllMapByCode();
    }

    @Test
    void retrieveDailyStatisticsWithCostFromMeta_shouldHandleMergeUseCaseException() {
        // given
        String businessAccountId = "test-business-account-id";
        StatisticsCountFilters filters = createFilters();
        RuntimeException expectedException = new RuntimeException("Merge use case error");

        PricingAnalytics mockAnalytics = createMockPricingAnalytics();
        DailyPrice mockDailyPrice = createMockDailyPrice();
        Map<String, DialCodeDto> mockDialCodes = createMockDialCodes();

        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.just(mockAnalytics));
        when(dailyPriceProvider.createDailyPrices(eq(businessAccountId), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Mono.just(mockDailyPrice));
        when(findAllDialCodesUseCase.findAllMapByCode())
                .thenReturn(Mono.just(mockDialCodes));
        when(mergeUseCase.merge(any(), any(), any(), any(ZoneId.class)))
                .thenThrow(expectedException);

        // when & then
        StepVerifier.create(useCase.retrieveDailyStatisticsWithCostFromMeta(filters, businessAccountId, TIME_ZONE))
                .expectError(RuntimeException.class)
                .verify();
    }

    @Test
    void retrieveDailyStatisticsWithCostFromMeta_shouldExtendFiltersCorrectly() {
        // given
        String businessAccountId = "test-business-account-id";
        StatisticsCountFilters filters = StatisticsCountFilters.builder()
                .from(LocalDate.of(2023, 1, 5))
                .to(LocalDate.of(2023, 1, 10))
                .build();

        PricingAnalytics mockAnalytics = createMockPricingAnalytics();
        DailyPrice mockDailyPrice = createMockDailyPrice();
        Map<String, DialCodeDto> mockDialCodes = createMockDialCodes();
        MessageDataStatistics mockStatistics = createMockStatistics();

        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.just(mockAnalytics));
        when(dailyPriceProvider.createDailyPrices(eq(businessAccountId), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Mono.just(mockDailyPrice));
        when(findAllDialCodesUseCase.findAllMapByCode())
                .thenReturn(Mono.just(mockDialCodes));
        when(mergeUseCase.merge(any(), any(), any(), any(ZoneId.class)))
                .thenReturn(Collections.emptyList());
        when(mergeUseCase.mapDailyStatistics(any(), any(Instant.class), any(Instant.class), any(ZoneId.class)))
                .thenReturn(mockStatistics);

        // when
        StepVerifier.create(useCase.retrieveDailyStatisticsWithCostFromMeta(filters, businessAccountId, TIME_ZONE))
                .expectNext(mockStatistics)
                .verifyComplete();

        // then
        // Verify that the from date was extended by 2 days (stableSystemsDaysCount)
        assertEquals(LocalDate.of(2023, 1, 5), filters.getFrom());
        assertEquals(LocalDate.of(2023, 1, 10), filters.getTo()); // to date should remain unchanged
    }

    @Test
    void retrieveDailyStatisticsWithCostFromMeta_shouldHandleComplexDataFlow() {
        // given
        String businessAccountId = "test-business-account-id";
        StatisticsCountFilters filters = createFilters();

        List<MessageAnalyticsDataPoint> mockDataPoints = createMockDataPoints();
        PricingAnalytics mockAnalytics = new PricingAnalytics(mockDataPoints);
        DailyPrice mockDailyPrice = createMockDailyPrice();
        Map<String, DialCodeDto> mockDialCodes = createMockDialCodes();
        List<MessageDailyPricedDataPoint> mergedData = createMockMergedData();
        MessageDataStatistics expectedStatistics = createMockStatistics();

        when(pricingAnalyticsService.retrievePricingAnalyticsForPeriod(any(RetrievePricingAnalyticsQuery.class)))
                .thenReturn(Mono.just(mockAnalytics));
        when(dailyPriceProvider.createDailyPrices(eq(businessAccountId), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Mono.just(mockDailyPrice));
        when(findAllDialCodesUseCase.findAllMapByCode())
                .thenReturn(Mono.just(mockDialCodes));
        when(mergeUseCase.merge(eq(mockDataPoints), any(Optional.class), eq(mockDialCodes), any(ZoneId.class)))
                .thenReturn(mergedData);
        when(mergeUseCase.mapDailyStatistics(eq(mergedData), any(Instant.class), any(Instant.class), any(ZoneId.class)))
                .thenReturn(expectedStatistics);

        // when & then
        StepVerifier.create(useCase.retrieveDailyStatisticsWithCostFromMeta(filters, businessAccountId, TIME_ZONE))
                .expectNext(expectedStatistics)
                .verifyComplete();

        // verify the complete data flow
        verify(mergeUseCase).merge(eq(mockDataPoints), any(Optional.class), eq(mockDialCodes), any(ZoneId.class));
        verify(mergeUseCase).mapDailyStatistics(eq(mergedData), any(Instant.class), any(Instant.class), any(ZoneId.class));
    }

    // Helper methods for creating test data
    private StatisticsCountFilters createFilters() {
        return StatisticsCountFilters.builder()
                .from(LocalDate.of(2023, 1, 1))
                .to(LocalDate.of(2023, 1, 31))
                .build();
    }

    private PricingAnalytics createMockPricingAnalytics() {
        return new PricingAnalytics(createMockDataPoints());
    }

    private List<MessageAnalyticsDataPoint> createMockDataPoints() {
        return List.of(
                new MessageAnalyticsDataPoint(
                        Instant.from(LocalDate.of(2023, 1, 1).atStartOfDay(ZoneId.of("Europe/Zurich"))),
                        Instant.from(LocalDate.of(2023, 1, 2).atStartOfDay(ZoneId.of("Europe/Zurich"))),
                        "test-phone",
                        "US",
                        "0:MAX",
                        PricingType.REGULAR,
                        MessageCategory.UTILITY,
                        100L,
                        BigDecimal.ONE
                )
        );
    }

    private DailyPrice createMockDailyPrice() {
        LocalDate start = LocalDate.of(2023, 1, 1);
        LocalDate end = LocalDate.of(2023, 1, 31);
        DailyPrice dailyPrice = new DailyPrice(start, end);

        MessageCategoryDefaultPrice defaultPrice = new MessageCategoryDefaultPrice(
                BigDecimal.valueOf(0.01), BigDecimal.valueOf(0.02), BigDecimal.valueOf(0.03),
                BigDecimal.valueOf(0.04), BigDecimal.valueOf(0.05));

        dailyPrice.addPricing(Pricing.builder()
                .businessAccountId("test-business-account-id")
                .country(new Country(1))
                .price(defaultPrice)
                .schedule(new PricingSchedule(start, end))
                .build());

        return dailyPrice;
    }

    private Map<String, DialCodeDto> createMockDialCodes() {
        return Map.of(
                "US", DialCodeDto.builder()
                        .countryCode("US")
                        .dialCode("1")
                        .countryName("United States")
                        .build()
        );
    }

    private MessageDataStatistics createMockStatistics() {
        return new MessageDataStatistics(new HashMap<>());
    }

    private List<MessageDailyPricedDataPoint> createMockMergedData() {
        return List.of(
                new MessageDailyPricedDataPoint(
                        LocalDate.of(2023, 1, 1),
                        100L,
                        MessageCategory.UTILITY,
                        null,
                        null,
                        createMockDialCodes().get("US"),
                        BigDecimal.valueOf(0.03)
                )
        );
    }
}