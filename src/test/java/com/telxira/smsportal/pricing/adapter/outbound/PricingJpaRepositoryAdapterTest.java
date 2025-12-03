package com.telxira.smsportal.pricing.adapter.outbound;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.pricing.core.model.*;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureTestDatabase(replace = NONE)
@Import(MockedRabbitMqConfig.class)
class PricingJpaRepositoryAdapterTest {

    @Autowired
    private PricingRepository pricingRepository;

    @Autowired
    private PricingJpaRepository pricingJpaRepository;

    @Test
    void findActivePricingActiveWithEndDate() {
        LocalDate startDate = LocalDate.of(2024, 3, 10);
        LocalDate endDate = LocalDate.of(2222, 3, 15);
        createPricing("1", 48, startDate, endDate);

        RetrieveActivePricingForCountryQuery query = new RetrieveActivePricingForCountryQuery(
                new Country(48), "1"
        );

        Optional<Pricing> byBusinessAccountId = pricingRepository.findActivePricingByCountry(query);
        assertNotNull(byBusinessAccountId.get());
    }

    @Test
    void findActivePricingActiveWithoutEndDate() {
        LocalDate startDate = LocalDate.of(2024, 3, 10);
        createPricing("2", 48, startDate, null);
        RetrieveActivePricingForCountryQuery query = new RetrieveActivePricingForCountryQuery(
                new Country(48), "2"
        );

        Optional<Pricing> byBusinessAccountId = pricingRepository.findActivePricingByCountry(query);
        assertNotNull(byBusinessAccountId.get());
    }

    @Test
    void findActivePricingActiveEmpty() {
        LocalDate startDate = LocalDate.of(2024, 3, 10);
        LocalDate endDate = LocalDate.of(2024, 3, 10);
        createPricing("3", 48, startDate, endDate);

        RetrieveActivePricingForCountryQuery query = new RetrieveActivePricingForCountryQuery(
                new Country(48), "3"
        );

        Optional<Pricing> byBusinessAccountId = pricingRepository.findActivePricingByCountry(query);
        assertEquals(Optional.empty(), byBusinessAccountId);
    }

    private void createPricing(String businessAccId, int callingCode,
                               LocalDate startDate, LocalDate endDate) {
        Pricing pricing = Pricing.builder()
                .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE))
                .businessAccountId(businessAccId)
                .schedule(new PricingSchedule(startDate, endDate))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .country(new Country(callingCode))
                .build();
        pricingJpaRepository.save(pricing);
    }

}