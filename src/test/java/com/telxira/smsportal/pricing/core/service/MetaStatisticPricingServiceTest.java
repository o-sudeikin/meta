package com.telxira.smsportal.pricing.core.service;

import com.telxira.smsportal.meta.core.model.ConversationAnalytics;
import com.telxira.smsportal.meta.core.model.ConversationAnalyticsDataPoint;
import com.telxira.smsportal.meta.core.model.ConversationType;
import com.telxira.smsportal.meta.core.model.balance.ConversationDataStatistics;
import com.telxira.smsportal.meta.core.usecase.analytics.RetrieveCurrentYearMessagesCountUseCase;
import com.telxira.smsportal.meta.expose.ConversationCategory;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.DialCodeDto;
import com.telxira.smsportal.pricing.core.model.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Deprecated since Meta introduced new pricing analytics.
 */
@Disabled
@Deprecated
class MetaStatisticPricingServiceTest {

    private final MetaStatisticPricingService metaStatisticPricingService = new MetaStatisticPricingService();

    @Test
    void shouldMergePricesToMetaDataAndSimplifyIt() {
        List<SimpleDataPointWithCost> merge = metaStatisticPricingService.merge(createMetaTestData(), createPriceData(), crateDialCodeDtoMap());

        assertEquals(merge,
                List.of(
                        new SimpleDataPointWithCost(LocalDate.of(2024, 3, 29), 2, ConversationCategory.MARKETING, new DialCodeDto("48", "Poland", "PL"), new BigDecimal("1")),
                        new SimpleDataPointWithCost(LocalDate.of(2024, 3, 28), 1, ConversationCategory.SERVICE, new DialCodeDto("48", "Poland", "PL"), BigDecimal.ZERO),
                        new SimpleDataPointWithCost(LocalDate.of(2024, 3, 22), 1, ConversationCategory.SERVICE, new DialCodeDto("48", "Poland", "PL"), BigDecimal.ZERO),
                        new SimpleDataPointWithCost(LocalDate.of(2024, 3, 11), 1, ConversationCategory.UTILITY, new DialCodeDto("33", "France", "FR"), new BigDecimal("10")),
                        new SimpleDataPointWithCost(LocalDate.of(2024, 3, 26), 1, ConversationCategory.SERVICE, new DialCodeDto("48", "Poland", "PL"), BigDecimal.ZERO)
                ));
    }

    @Test
    void shouldReturnEmptyData() {
        List<SimpleDataPointWithCost> merge = metaStatisticPricingService.merge(createEmptyTestDataFromAnalytics(), createPriceData(), crateDialCodeDtoMap());
        assertEquals(0, merge.size());
    }

    private static Map<String, DialCodeDto> crateDialCodeDtoMap() {
        DialCodeDto poland = DialCodeDto.builder().dialCode("48").countryCode("PL").countryName("Poland").build();
        DialCodeDto france = DialCodeDto.builder().dialCode("33").countryCode("FR").countryName("France").build();

        Map<String, DialCodeDto> dialCodeDtoMap = new HashMap<>();
        dialCodeDtoMap.put("PL", poland);
        dialCodeDtoMap.put("FR", france);
        return dialCodeDtoMap;
    }

    private static Optional<DailyPrices> createPriceData() {
        LocalDate start = LocalDate.of(2020, 1, 1);
        LocalDate end = LocalDate.of(2025, 1, 1);

        DailyPrices dailyPrices = new DailyPrices(start, end);
        dailyPrices.addPricing(Pricing.builder()
                .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO))
                .businessAccountId("buId")
                .schedule(new PricingSchedule(start, end))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .country(new Country(48)).build());
        dailyPrices.addPricing(Pricing.builder()
                .price(new MessageCategoryDefaultPrice(BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN))
                .businessAccountId("buId")
                .schedule(new PricingSchedule(start, null))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .country(new Country(33)).build());
        return Optional.of(dailyPrices);
    }


    private static List<ConversationAnalyticsDataPoint> createMetaTestData() {
        return new ConversationAnalytics(List.of(
                new ConversationAnalyticsDataPoint(
                        Instant.ofEpochSecond(1711666800), //29/03/2024, 00:00:00
                        Instant.ofEpochSecond(1711753200),
                        2,
                        ConversationType.REGULAR,
                        "PL",
                        0.0,
                        "MARKETING"
                ),
                new ConversationAnalyticsDataPoint(
                        Instant.ofEpochSecond(1711580400), //28/03/2024, 00:00:00
                        Instant.ofEpochSecond(1711666800),
                        1,
                        ConversationType.FREE_TIER,
                        "PL",
                        0.0,
                        "SERVICE"
                ),
                new ConversationAnalyticsDataPoint(
                        Instant.ofEpochSecond(1711062000), //22/03/2024, 00:00:00
                        Instant.ofEpochSecond(1711148400),
                        1,
                        ConversationType.FREE_TIER,
                        "PL",
                        0.0,
                        "SERVICE"
                ),
                new ConversationAnalyticsDataPoint(
                        Instant.ofEpochSecond(1710111600),//11/03/2024, 00:00:00
                        Instant.ofEpochSecond(1710198000),
                        1,
                        ConversationType.REGULAR,
                        "FR",
                        0.0619,
                        "UTILITY"
                ),
                new ConversationAnalyticsDataPoint(
                        Instant.ofEpochSecond(1711407600),//26/03/2024, 00:00:00
                        Instant.ofEpochSecond(1711494000),
                        1,
                        ConversationType.FREE_TIER,
                        "PL",
                        0.0,
                        "SERVICE"
                )
        )).dataPoints();
    }

    private static List<ConversationAnalyticsDataPoint> createEmptyTestDataFromAnalytics() {
        return new ConversationAnalytics(List.of()).dataPoints();
    }

    @Test
    void shouldMapEmptyData() {
        Instant start = Instant.ofEpochSecond(1710111600);//11/03/2024, 00:00:00
        Instant end = Instant.ofEpochSecond(1711407600);//26/03/2024, 00:00:00
        ConversationDataStatistics conversationDataStatistics = metaStatisticPricingService.mapDailyStatistics(new ArrayList<>(), start, end);
        assertEquals(16, conversationDataStatistics.getDailyStats().size());
    }

    @Test
    void shouldReturnNotEmptyData() {
        Instant start = Instant.ofEpochSecond(1710111600);//11/03/2024, 00:00:00
        Instant end = Instant.ofEpochSecond(1711407600);//26/03/2024, 00:00:00
        ConversationDataStatistics conversationDataStatistics = metaStatisticPricingService.mapDailyStatistics(simpleDataList, start, end);
        assertEquals(16, conversationDataStatistics.getDailyStats().size());
        assertEquals(new BigDecimal("1"), conversationDataStatistics.getDailyStats().get(LocalDate.of(2024, 3, 24)).countries().get("PL").categories().get(ConversationCategory.MARKETING).getUnitCost());
        assertEquals(2, conversationDataStatistics.getDailyStats().get(LocalDate.of(2024, 3, 24)).countries().get("PL").categories().get(ConversationCategory.MARKETING).getAmount());
        assertEquals(new BigDecimal("0.5"), conversationDataStatistics.getDailyStats().get(LocalDate.of(2024, 3, 24)).countries().get("PL").categories().get(ConversationCategory.SERVICE).getUnitCost());
        assertEquals(1, conversationDataStatistics.getDailyStats().get(LocalDate.of(2024, 3, 24)).countries().get("PL").categories().get(ConversationCategory.SERVICE).getAmount());
        assertEquals(new BigDecimal("10"), conversationDataStatistics.getDailyStats().get(LocalDate.of(2024, 3, 24)).countries().get("FR").categories().get(ConversationCategory.UTILITY).getUnitCost());
        assertEquals(10, conversationDataStatistics.getDailyStats().get(LocalDate.of(2024, 3, 24)).countries().get("FR").categories().get(ConversationCategory.UTILITY).getAmount());

        assertEquals(new BigDecimal("102.5"), conversationDataStatistics.getDailyStats().get(LocalDate.of(2024, 3, 24)).getTotalCostPerDay());
        assertEquals(new BigDecimal("100"), conversationDataStatistics.getDailyStats().get(LocalDate.of(2024, 3, 24)).countries().get("FR").getTotalCostPerCountry());
        assertEquals(new BigDecimal("2.5"), conversationDataStatistics.getDailyStats().get(LocalDate.of(2024, 3, 24)).countries().get("PL").getTotalCostPerCountry());
    }


    private static final List<SimpleDataPointWithCost> simpleDataList = List.of(
            new SimpleDataPointWithCost(LocalDate.of(2024, 3, 24), 2, ConversationCategory.MARKETING, new DialCodeDto("48", "Poland", "PL"), new BigDecimal("1")),
            new SimpleDataPointWithCost(LocalDate.of(2024, 3, 24), 1, ConversationCategory.SERVICE, new DialCodeDto("48", "Poland", "PL"), new BigDecimal("0.5")),
            new SimpleDataPointWithCost(LocalDate.of(2024, 3, 22), 1, ConversationCategory.SERVICE, new DialCodeDto("48", "Poland", "PL"), BigDecimal.ZERO),
            new SimpleDataPointWithCost(LocalDate.of(2024, 3, 24), 10, ConversationCategory.UTILITY, new DialCodeDto("33", "France", "FR"), new BigDecimal("10")),
            new SimpleDataPointWithCost(LocalDate.of(2024, 3, 26), 1, ConversationCategory.SERVICE, new DialCodeDto("48", "Poland", "PL"), BigDecimal.ZERO)
    );

    @Test
    void shouldThrowExceptionBecauseCountryIsNoInDictionary() {
        assertThrows(CountryNotFoundException.class, () -> metaStatisticPricingService.merge(createNotExistedCountry(), createPriceData(), crateDialCodeDtoMap()));
    }

    private static List<ConversationAnalyticsDataPoint> createNotExistedCountry() {
        return new ConversationAnalytics(List.of(
                new ConversationAnalyticsDataPoint(
                        Instant.ofEpochSecond(1711666800), //29/03/2024, 00:00:00
                        Instant.ofEpochSecond(1711753200),
                        2,
                        ConversationType.REGULAR,
                        "XX",
                        0.0,
                        "MARKETING"
                )
        )).dataPoints();
    }
}