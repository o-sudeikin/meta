
package com.telxira.smsportal.pricing.core.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class DailyPriceTest {

    LocalDate start = LocalDate.of(1985, 5, 5);
    LocalDate end = LocalDate.of(1985, 10, 5);
    DailyPrice dailyPrice;

    @BeforeEach
    void setUp() {
        this.dailyPrice = new DailyPrice(start, end);
    }

    @Test
    void shouldNotAllowedToAddPriceForMismatchingPeriods() {
        Pricing pricing1 = Pricing.builder()
                .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE))
                .pricingTiers(Collections.emptyList())
                .businessAccountId("buId")
                .schedule(new PricingSchedule(end.plusDays(1), null))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .country(new Country(48)).build();
        assertThrows(IllegalArgumentException.class, () -> dailyPrice.addPricing(pricing1));

        Pricing pricing2 = Pricing.builder()
                .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE))
                .pricingTiers(Collections.emptyList())
                .businessAccountId("buId")
                .schedule(new PricingSchedule(end.plusDays(1), end.plusDays(10)))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .country(new Country(48)).build();
        assertThrows(IllegalArgumentException.class, () -> dailyPrice.addPricing(pricing2));

        Pricing pricing3 = Pricing.builder()
                .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE))
                .pricingTiers(Collections.emptyList())
                .businessAccountId("buId")
                .schedule(new PricingSchedule(start.minusDays(10), start.minusDays(1)))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .country(new Country(48)).build();
        assertThrows(IllegalArgumentException.class, () -> dailyPrice.addPricing(pricing3));
    }

    @Test
    void shouldAddPrice() {
        dailyPrice.addPricing(Pricing.builder()
                .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE))
                .pricingTiers(Collections.emptyList())
                .businessAccountId("buId")
                .schedule(new PricingSchedule(LocalDate.of(1985, 5, 5), LocalDate.of(1985, 5, 5)))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .country(new Country(48)).build());

        assertNotNull(dailyPrice.getPriceMap(LocalDate.of(1985, 5, 5), new Country(48)));
        assertNull(dailyPrice.getPriceMap(LocalDate.of(1985, 5, 6), new Country(48)));
        assertNull(dailyPrice.getPriceMap(LocalDate.of(1985, 5, 5), new Country(51)));
        assertNull(dailyPrice.getPriceMap(LocalDate.of(1985, 5, 6), new Country(51)));
    }

    @Test
    void shouldAddPriceWithNullEnd() {
        dailyPrice.addPricing(Pricing.builder()
                .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE))
                .pricingTiers(Collections.emptyList())
                .businessAccountId("buId")
                .schedule(new PricingSchedule(LocalDate.of(1985, 5, 6), null))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .country(new Country(48))
                .build());

        assertNull(dailyPrice.getPriceMap(LocalDate.of(1985, 5, 5), new Country(48)));
        assertNotNull(dailyPrice.getPriceMap(LocalDate.of(1985, 5, 6), new Country(48)));
        assertNotNull(dailyPrice.getPriceMap(LocalDate.of(1985, 6, 10), new Country(48)));
        assertNotNull(dailyPrice.getPriceMap(end, new Country(48)));
        assertThrows(IllegalArgumentException.class, () -> dailyPrice.getPriceMap(end.plusDays(1), new Country(48)));
    }

    @Test
    void shouldNotGetPriceOutOfTheScope() {
        dailyPrice.addPricing(Pricing.builder()
                .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE))
                .pricingTiers(Collections.emptyList())
                .businessAccountId("buId")
                .schedule(new PricingSchedule(LocalDate.of(1985, 5, 5), null))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .country(new Country(48)).build());

        assertThrows(IllegalArgumentException.class, () -> dailyPrice.getPriceMap(start.minusDays(1), new Country(48)));
        assertThrows(IllegalArgumentException.class, () -> dailyPrice.getPriceMap(end.plusDays(1), new Country(48)));
    }

    @Test
    void shouldAddAndGetPricesCorrectly() {
        dailyPrice.addPricing(Pricing.builder()
                .price(new MessageCategoryDefaultPrice(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO))
                .pricingTiers(Collections.emptyList())
                .businessAccountId("buId")
                .schedule(new PricingSchedule(start.minusDays(10), start.plusDays(10)))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .country(new Country(48)).build());
        dailyPrice.addPricing(Pricing.builder()
                .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE))
                .pricingTiers(Collections.emptyList())
                .businessAccountId("buId")
                .schedule(new PricingSchedule(start.plusDays(11), start.plusDays(30)))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .country(new Country(48)).build());
        dailyPrice.addPricing(Pricing.builder()
                .price(new MessageCategoryDefaultPrice(BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN))
                .pricingTiers(Collections.emptyList())
                .businessAccountId("buId")
                .schedule(new PricingSchedule(start.plusDays(31), null))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .country(new Country(48)).build());
        dailyPrice.addPricing(Pricing.builder()
                .price(new MessageCategoryDefaultPrice(BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN))
                .pricingTiers(Collections.emptyList())
                .businessAccountId("buId")
                .schedule(new PricingSchedule(start.minusDays(31), null))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .country(new Country(33)).build());

        assertEquals(BigDecimal.ZERO, dailyPrice.getPriceMap(start, new Country(48)).defaultPrice().marketingPrice());
        assertEquals(BigDecimal.ZERO, dailyPrice.getPriceMap(start.plusDays(9), new Country(48)).defaultPrice().marketingPrice());
        assertEquals(BigDecimal.ZERO, dailyPrice.getPriceMap(start.plusDays(10), new Country(48)).defaultPrice().marketingPrice());
        assertEquals(BigDecimal.ONE, dailyPrice.getPriceMap(start.plusDays(11), new Country(48)).defaultPrice().marketingPrice());
        assertEquals(BigDecimal.ONE, dailyPrice.getPriceMap(start.plusDays(15), new Country(48)).defaultPrice().marketingPrice());
        assertEquals(BigDecimal.ONE, dailyPrice.getPriceMap(start.plusDays(30), new Country(48)).defaultPrice().marketingPrice());
        assertEquals(BigDecimal.TEN, dailyPrice.getPriceMap(start.plusDays(31), new Country(48)).defaultPrice().marketingPrice());
        assertEquals(BigDecimal.TEN, dailyPrice.getPriceMap(start.plusDays(35), new Country(48)).defaultPrice().marketingPrice());
        assertEquals(BigDecimal.TEN, dailyPrice.getPriceMap(end, new Country(48)).defaultPrice().marketingPrice());

        assertEquals(BigDecimal.TEN, dailyPrice.getPriceMap(start, new Country(33)).defaultPrice().marketingPrice());
        assertEquals(BigDecimal.TEN, dailyPrice.getPriceMap(start.plusDays(9), new Country(33)).defaultPrice().marketingPrice());
        assertEquals(BigDecimal.TEN, dailyPrice.getPriceMap(start.plusDays(10), new Country(33)).defaultPrice().marketingPrice());
        assertEquals(BigDecimal.TEN, dailyPrice.getPriceMap(start.plusDays(11), new Country(33)).defaultPrice().marketingPrice());
        assertEquals(BigDecimal.TEN, dailyPrice.getPriceMap(start.plusDays(15), new Country(33)).defaultPrice().marketingPrice());
        assertEquals(BigDecimal.TEN, dailyPrice.getPriceMap(start.plusDays(30), new Country(33)).defaultPrice().marketingPrice());
        assertEquals(BigDecimal.TEN, dailyPrice.getPriceMap(start.plusDays(31), new Country(33)).defaultPrice().marketingPrice());
        assertEquals(BigDecimal.TEN, dailyPrice.getPriceMap(start.plusDays(35), new Country(33)).defaultPrice().marketingPrice());
        assertEquals(BigDecimal.TEN, dailyPrice.getPriceMap(end, new Country(33)).defaultPrice().marketingPrice());

        assertNull(dailyPrice.getPriceMap(start, new Country(31)));
        assertNull(dailyPrice.getPriceMap(start.plusDays(9), new Country(31)));
        assertNull(dailyPrice.getPriceMap(start.plusDays(10), new Country(31)));
        assertNull(dailyPrice.getPriceMap(start.plusDays(11), new Country(31)));
        assertNull(dailyPrice.getPriceMap(start.plusDays(15), new Country(31)));
        assertNull(dailyPrice.getPriceMap(start.plusDays(30), new Country(31)));
        assertNull(dailyPrice.getPriceMap(start.plusDays(31), new Country(31)));
        assertNull(dailyPrice.getPriceMap(start.plusDays(35), new Country(31)));
        assertNull(dailyPrice.getPriceMap(end, new Country(31)));
    }
}