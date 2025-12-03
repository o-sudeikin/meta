package com.telxira.smsportal.pricing.adapter.inbound.rest;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.pricing.core.model.*;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;

@SpringBootTest
@AutoConfigureWebTestClient
@AutoConfigureTestDatabase(replace = NONE)
@Import({MockedRabbitMqConfig.class})
@DirtiesContext
public class PricingRepositoryControllerTest {

    @Autowired
    private PricingRepository pricingRepository;

    @Test
    void shouldSetupPrice4DigitsAfterComma() {
        // given
        String businessIdCustomer1 = UUID.randomUUID().toString();
        Pricing pricing1 = Pricing.builder()
                .businessAccountId(businessIdCustomer1)
                .schedule(new PricingSchedule(
                        LocalDate.of(2200, 1, 1), LocalDate.of(2223, 12, 31)))
                .country(new Country(34))
                .price(
                        new MessageCategoryDefaultPrice(
                                new BigDecimal("0.1234"),
                                new BigDecimal("0.2345"),
                                new BigDecimal("0.3456"),
                                new BigDecimal("0.4567"),
                                new BigDecimal("0.5789")))
                .updateReason("update reason 1")
                .build();
        Pricing savePrice = pricingRepository.save(pricing1);

        Optional<Pricing> byId = pricingRepository.findById(savePrice.getId());
        Pricing pricing = byId.get();
        assertEquals(BigDecimal.valueOf(0.1234), pricing.getPrice().marketingPrice());
        assertEquals(BigDecimal.valueOf(0.2345), pricing.getPrice().utilityPrice());
        assertEquals(BigDecimal.valueOf(0.3456), pricing.getPrice().authenticationPrice());
        assertEquals(BigDecimal.valueOf(0.4567), pricing.getPrice().authInternationalPrice());
        assertEquals(BigDecimal.valueOf(0.5789), pricing.getPrice().servicePrice());
    }

}
