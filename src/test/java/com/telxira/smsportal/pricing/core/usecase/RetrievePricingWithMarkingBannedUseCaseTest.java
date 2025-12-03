package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.core.model.DictionaryDialCode;
import com.telxira.smsportal.meta.core.require.DictionaryDialCodesRepository;
import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.MessageCategoryDefaultPrice;
import com.telxira.smsportal.pricing.core.model.Pricing;
import com.telxira.smsportal.pricing.core.model.PricingSchedule;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureTestDatabase(replace = NONE)
@Import(MockedRabbitMqConfig.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class RetrievePricingWithMarkingBannedUseCaseTest {

    private final List<DictionaryDialCode> dictionaryDialCodes = new ArrayList<>();

    @Autowired
    private PricingRepository pricingRepository;

    @Autowired
    private DictionaryDialCodesRepository dictionaryDialCodesRepository;

    @Autowired
    private RetrievePricingWithMarkingBannedUseCase retrievePricingWithMarkingBannedUseCase;

    @BeforeAll
    void setUp() {
        dictionaryDialCodes.addAll(dictionaryDialCodesRepository.findAll());
    }

    @Test
    @Transactional
    void retrieveCountrySingleTest() {
        Pricing pricing = Pricing.builder()
                .country(new Country(380))
                .businessAccountId("someBusinessAccountId")
                .price(
                        new MessageCategoryDefaultPrice(
                                new BigDecimal("0.1"),
                                new BigDecimal("0.2"),
                                new BigDecimal("0.3"),
                                new BigDecimal("0.4"),
                                new BigDecimal("0.5")))
                .schedule(new PricingSchedule(
                        LocalDate.of(2023, 1, 1),
                        LocalDate.of(2030, 1, 1)))
                .build();
        pricingRepository.save(pricing);

        String result =
                retrievePricingWithMarkingBannedUseCase.retrieveCountryNameFromDialCode(pricing, dictionaryDialCodes);
        assertEquals("Ukraine", result);
    }

    @Test
    @Transactional
    void retrieveCountryMultipleCountriesTest() {
        Pricing pricing = Pricing.builder()
                .country(new Country(1))
                .businessAccountId("someBusinessAccountId")
                .price(
                        new MessageCategoryDefaultPrice(
                                new BigDecimal("0.1"),
                                new BigDecimal("0.2"),
                                new BigDecimal("0.3"),
                                new BigDecimal("0.4"),
                                new BigDecimal("0.5")))
                .schedule(new PricingSchedule(
                        LocalDate.of(2023, 1, 1),
                        LocalDate.of(2030, 1, 1)))
                .build();
        pricingRepository.save(pricing);

        String result = retrievePricingWithMarkingBannedUseCase.retrieveCountryNameFromDialCode(pricing, dictionaryDialCodes);
        assertEquals("Canada/USA", result);
    }

    @Test
    @Transactional
    void retrieveCountryEmptyListTest() {
        Pricing pricing = Pricing.builder()
                .country(new Country(2))
                .businessAccountId("someBusinessAccountId")
                .price(
                        new MessageCategoryDefaultPrice(
                                new BigDecimal("0.1"),
                                new BigDecimal("0.2"),
                                new BigDecimal("0.3"),
                                new BigDecimal("0.4"),
                                new BigDecimal("0.5")))
                .schedule(new PricingSchedule(
                        LocalDate.of(2023, 1, 1),
                        LocalDate.of(2030, 1, 1)))
                .build();
        pricingRepository.save(pricing);

        String result = retrievePricingWithMarkingBannedUseCase.retrieveCountryNameFromDialCode(pricing, dictionaryDialCodes);
        assertEquals("Unknown", result);
    }

    @Test
    @Transactional
    void retrieveCountryDuplicateEntriesTest() {
        Pricing pricing = Pricing.builder()
                .country(new Country(1))
                .businessAccountId("someBusinessAccountId")
                .price(
                        new MessageCategoryDefaultPrice(
                                new BigDecimal("0.1"),
                                new BigDecimal("0.2"),
                                new BigDecimal("0.3"),
                                new BigDecimal("0.4"),
                                new BigDecimal("0.5")))
                .schedule(new PricingSchedule(
                        LocalDate.of(2023, 1, 1),
                        LocalDate.of(2030, 1, 1)))
                .build();
        pricingRepository.save(pricing);

        String result = retrievePricingWithMarkingBannedUseCase.retrieveCountryNameFromDialCode(pricing, dictionaryDialCodes);
        assertEquals("Canada/USA", result);
    }

}
