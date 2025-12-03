package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.meta.core.model.MessageAnalyticsDataPoint;
import com.telxira.smsportal.meta.core.model.PricingType;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.DialCodeDto;
import com.telxira.smsportal.pricing.core.model.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class MergeAndMapStatisticUseCaseTest {
    private final MergeAndMapStatisticUseCase useCase = new MergeAndMapStatisticUseCase();

    @Test
    void mergeTest_shouldMergeSuccessfully() {
        //given
        List<MessageAnalyticsDataPoint> metaDataPoints = provideMetaDataPoints();
        Optional<DailyPrice> dailyPrice = provideDailyPrice();
        Map<String, DialCodeDto> dialCodeMap = provideDialCodes();

        ZoneId zone = ZoneId.of("Europe/Zurich");

        //when
        List<MessageDailyPricedDataPoint> mergeResult = useCase.merge(metaDataPoints, dailyPrice, dialCodeMap, zone);

        //then
        assertAll(() -> {
            assertNotNull(mergeResult);
            assertFalse(mergeResult.isEmpty());
            assertEquals(6, mergeResult.size());
            Map<String, List<MessageDailyPricedDataPoint>> byCountry = mergeResult.stream()
                    .collect(Collectors.groupingBy(point -> point.dialCode().countryCode()));
            assertEquals(2, byCountry.get("UA").size());
            assertEquals(4, byCountry.get("PL").size());
        });

    }

    @Test
    void mergeTest_withNullMessageAnalytics_shouldReturnEmptyList() {
        //given
        Optional<DailyPrice> dailyPrice = provideDailyPrice();
        Map<String, DialCodeDto> dialCodeMap = provideDialCodes();
        ZoneId zone = ZoneId.of("Europe/Zurich");

        //when
        List<MessageDailyPricedDataPoint> result = useCase.merge(null, dailyPrice, dialCodeMap, zone);

        //then
        assertTrue(result.isEmpty());
    }

    @Test
    void mergeTest_withEmptyDailyPrice_shouldThrowException() {
        //given
        List<MessageAnalyticsDataPoint> metaDataPoints = provideMetaDataPoints();
        Optional<DailyPrice> emptyDailyPrice = Optional.empty();
        Map<String, DialCodeDto> dialCodeMap = provideDialCodes();
        ZoneId zone = ZoneId.of("Europe/Zurich");

        //when & then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> useCase.merge(metaDataPoints, emptyDailyPrice, dialCodeMap, zone));
        assertEquals("Price validation error: dailyPrice is empty", exception.getMessage());
    }

    @Test
    void mergeTest_withMissingCountryInDialCodeMap_shouldThrowCountryNotFoundException() {
        //given
        List<MessageAnalyticsDataPoint> metaDataPoints = List.of(
                new MessageAnalyticsDataPoint(
                        Instant.from(LocalDate.of(2020, 1, 1).atTime(22, 0)
                                .atZone(ZoneId.of("Europe/Zurich"))),
                        Instant.from(LocalDate.of(2020, 1, 2).atTime(22, 0)
                                .atZone(ZoneId.of("Europe/Zurich"))),
                        "447488838897",
                        "UNKNOWN_COUNTRY", // Country not in dial code map
                        "0:MAX",
                        PricingType.REGULAR,
                        MessageCategory.UTILITY,
                        3L,
                        BigDecimal.ONE
                )
        );
        Optional<DailyPrice> dailyPrice = provideDailyPrice();
        Map<String, DialCodeDto> dialCodeMap = provideDialCodes();
        ZoneId zone = ZoneId.of("Europe/Zurich");

        //when & then
        assertThrows(CountryNotFoundException.class,
                () -> useCase.merge(metaDataPoints, dailyPrice, dialCodeMap, zone));
    }


    private static List<MessageAnalyticsDataPoint> provideMetaDataPoints() {
        return List.of(
                new MessageAnalyticsDataPoint(
                        Instant.from(LocalDate.of(2020, 1, 1).atTime(22, 0)
                                .atZone(ZoneId.of("Europe/Zurich"))),
                        Instant.from(LocalDate.of(2020, 1, 2).atTime(22, 0)
                                .atZone(ZoneId.of("Europe/Zurich"))),
                        "447488838897",
                        "PL",
                        "0:MAX",
                        PricingType.REGULAR,
                        MessageCategory.UTILITY,
                        3L,
                        BigDecimal.ONE
                ),
                new MessageAnalyticsDataPoint(
                        Instant.from(LocalDate.of(2020, 1, 1).atTime(22, 0)
                                .atZone(ZoneId.of("Europe/Zurich"))),
                        Instant.from(LocalDate.of(2020, 1, 2).atTime(22, 0)
                                .atZone(ZoneId.of("Europe/Zurich"))),
                        "447488838897",
                        "UA",
                        "0:10000",
                        PricingType.REGULAR,
                        MessageCategory.UTILITY,
                        3L,
                        BigDecimal.ONE
                ),
                new MessageAnalyticsDataPoint(
                        Instant.from(LocalDate.of(2020, 1, 2).atTime(22, 0)
                                .atZone(ZoneId.of("Europe/Zurich"))),
                        Instant.from(LocalDate.of(2020, 1, 3).atTime(22, 0)
                                .atZone(ZoneId.of("Europe/Zurich"))),
                        "447488838897",
                        "PL",
                        "0:MAX",
                        PricingType.REGULAR,
                        MessageCategory.UTILITY,
                        10L,
                        BigDecimal.ONE
                ),
                new MessageAnalyticsDataPoint(
                        Instant.from(LocalDate.of(2020, 1, 3).atTime(22, 0)
                                .atZone(ZoneId.of("Europe/Zurich"))),
                        Instant.from(LocalDate.of(2020, 1, 4).atTime(22, 0)
                                .atZone(ZoneId.of("Europe/Zurich"))),
                        "447488838897",
                        "PL",
                        "0:MAX",
                        PricingType.REGULAR,
                        MessageCategory.UTILITY,
                        1L,
                        BigDecimal.ONE
                ),
                new MessageAnalyticsDataPoint(
                        Instant.from(LocalDate.of(2020, 1, 4).atTime(22, 0)
                                .atZone(ZoneId.of("Europe/Zurich"))),
                        Instant.from(LocalDate.of(2020, 1, 5).atTime(22, 0)
                                .atZone(ZoneId.of("Europe/Zurich"))),
                        "447488838897",
                        "PL",
                        "0:MAX",
                        PricingType.REGULAR,
                        MessageCategory.UTILITY,
                        1L,
                        BigDecimal.ONE
                ),
                new MessageAnalyticsDataPoint(
                        Instant.from(LocalDate.of(2020, 1, 4).atTime(22, 0)
                                .atZone(ZoneId.of("Europe/Zurich"))),
                        Instant.from(LocalDate.of(2020, 1, 5).atTime(22, 0)
                                .atZone(ZoneId.of("Europe/Zurich"))),
                        "447488838897",
                        "UA",
                        "0:10000",
                        PricingType.REGULAR,
                        MessageCategory.UTILITY,
                        22L,
                        BigDecimal.ONE
                )
        );
    }

    private static Optional<DailyPrice> provideDailyPrice() {
        LocalDate start = LocalDate.of(2020, 1, 1);
        LocalDate end = LocalDate.of(2020, 1, 31);
        DailyPrice dailyPrice = new DailyPrice(start, end);
        MessageCategoryDefaultPrice defaultPrice = new MessageCategoryDefaultPrice(
                BigDecimal.valueOf(1), BigDecimal.valueOf(2), BigDecimal.valueOf(3),
                BigDecimal.valueOf(4), BigDecimal.valueOf(5));
        dailyPrice.addPricing(Pricing.builder()
                .businessAccountId("accId")
                .country(new Country(48))
                .price(defaultPrice)
                .schedule(new PricingSchedule(start, end))
                .build());

        dailyPrice.addPricing(Pricing.builder()
                .businessAccountId("accId")
                .country(new Country(380))
                .price(defaultPrice)
                .schedule(new PricingSchedule(start, end))
                .pricingTiers(provideTiers())
                .build());

        return Optional.of(dailyPrice);

    }

    private static List<PricingTier> provideTiers() {
        return List.of(
                PricingTier.builder()
                        .price(BigDecimal.ONE)
                        .ranges(List.of(PricingTierRange.builder()
                                .category(PricingTierCategory.UTILITY)
                                .country(new Country(380))
                                .lower(0L)
                                .upper(10_000L)
                                .useUpperMax(false)
                                .tierType(PricingTierRange.TierType.LIST)
                                .schedule(new TiersSchedule(LocalDate.of(2019, 1, 1), null))
                                .build()))
                        .build()
        );
    }

    private static Map<String, DialCodeDto> provideDialCodes() {
        return Map.of(
                "PL", DialCodeDto.builder()
                        .countryCode("PL")
                        .dialCode("48")
                        .countryName("Poland")
                        .build(),
                "UA", DialCodeDto.builder()
                        .countryCode("UA")
                        .dialCode("380")
                        .countryName("Ukraine")
                        .build());
    }

}