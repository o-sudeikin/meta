package com.telxira.smsportal.pricing.adapter.outbound;

import com.telxira.smsportal.meta.DatabaseTest;
import com.telxira.smsportal.pricing.core.model.MessageCategoryDefaultPrice;
import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.Pricing;
import com.telxira.smsportal.pricing.core.model.PricingSchedule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PricingJpaRepositoryTest extends DatabaseTest {

    @Autowired
    private PricingJpaRepository pricingJpaRepository;

    private final String businessAccountId1 = "1";
    private final String businessAccountId2 = "2";


    @BeforeEach
    void setUp() {
        this.pricingJpaRepository.deleteAll();

        //Poland
        createPriceBusinessAccountId1(LocalDate.of(2023, 1, 1), LocalDate.of(2023, 1, 31), new Country(48));
        createPriceBusinessAccountId1(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31), new Country(48));
        createPriceBusinessAccountId1(LocalDate.of(2024, 2, 1), LocalDate.of(2024, 2, 29), new Country(48));
        createPriceBusinessAccountId1(LocalDate.of(2024, 3, 1), null, new Country(48));

        //Usa
        createPriceBusinessAccountId1(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31), new Country(1));
        createPriceBusinessAccountId1(LocalDate.of(2024, 2, 1), LocalDate.of(2024, 2, 29), new Country(1));
        createPriceBusinessAccountId1(LocalDate.of(2024, 3, 1), LocalDate.of(2024, 3, 31), new Country(1));

        //Poland BusinessAccountId2
        createPriceBusinessAccountId2(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31), new Country(48));
        createPriceBusinessAccountId2(LocalDate.of(2024, 2, 1), LocalDate.of(2024, 2, 29), new Country(48));
        createPriceBusinessAccountId2(LocalDate.of(2024, 3, 1), LocalDate.of(2024, 3, 31), new Country(48));

    }

    @Test
    void shouldFindPricesForThePeriodInsideOnePriceRangeWithNullAndNotNullEndDate() {
        LocalDate startDate = LocalDate.of(2024, 3, 10);
        LocalDate endDate = LocalDate.of(2024, 3, 15);

        List<Pricing> byBusinessAccountId = pricingJpaRepository.findAllPricesUsedInPeriodByBusinessAccountId(businessAccountId1, startDate, endDate);
        assertEquals(2, byBusinessAccountId.size());
    }

    @Test
    void shouldFindPricesForThePeriodOverTreePricesRange() {
        LocalDate startDate = LocalDate.of(2024, 2, 1);
        LocalDate endDate = LocalDate.of(2024, 2, 29);

        List<Pricing> byBusinessAccountId = pricingJpaRepository.findAllPricesUsedInPeriodByBusinessAccountId(businessAccountId1, startDate, endDate);
        assertEquals(2, byBusinessAccountId.size());
    }

    @Test
    void shouldFindPricesForThePeriodOverTreePricesExactDaysRange() {
        LocalDate startDate = LocalDate.of(2024, 1, 10);
        LocalDate endDate = LocalDate.of(2024, 3, 15);

        List<Pricing> byBusinessAccountId = pricingJpaRepository.findAllPricesUsedInPeriodByBusinessAccountId(businessAccountId1, startDate, endDate);
        assertEquals(6, byBusinessAccountId.size());
    }

    @Test
    void shouldFindPricesForTheStartingBeforePeriodWithEndDateNull() {
        LocalDate startDate = LocalDate.of(2024, 2, 10);
        LocalDate endDate = LocalDate.of(2024, 5, 15);

        List<Pricing> byBusinessAccountId = pricingJpaRepository.findAllPricesUsedInPeriodByBusinessAccountId(businessAccountId1, startDate, endDate);
        assertEquals(4, byBusinessAccountId.size());
    }

    private void createPriceBusinessAccountId1(LocalDate startDate, LocalDate endDate, Country country) {
        Pricing pricing = Pricing.builder()
                .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE))
                .businessAccountId(businessAccountId1)
                .schedule(new PricingSchedule(startDate, endDate))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .country(country).build();
        pricingJpaRepository.save(pricing);
    }

    private void createPriceBusinessAccountId2(LocalDate startDate, LocalDate endDate, Country country) {
        Pricing pricing = Pricing.builder()
                .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE))
                .businessAccountId(businessAccountId2)
                .schedule(new PricingSchedule(startDate, endDate))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .country(country).build();
        pricingJpaRepository.save(pricing);
    }

}