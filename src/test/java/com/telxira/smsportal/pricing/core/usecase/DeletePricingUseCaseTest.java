package com.telxira.smsportal.pricing.core.usecase;


import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaTenant;
import com.telxira.smsportal.meta.outbound.persistence.MetaAccountEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaTenantEntityRepository;
import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.MessageCategoryDefaultPrice;
import com.telxira.smsportal.pricing.core.model.Pricing;
import com.telxira.smsportal.pricing.core.model.PricingSchedule;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureTestDatabase(replace = NONE)
@Import(MockedRabbitMqConfig.class)
class DeletePricingUseCaseTest {

    @Autowired
    private DeletePricingUseCase deletePricingUseCase;

    @Autowired
    private PricingRepository pricingRepository;

    @Autowired
    private MetaAccountEntityRepository metaAccountRepository;

    @Autowired
    private MetaTenantEntityRepository metaTenantRepository;

    @AfterEach
    void tearDown() {
        pricingRepository.deleteAll();
        metaAccountRepository.deleteAll();
        metaTenantRepository.deleteAll();
    }

    @BeforeEach
    void init() {
        MetaTenant metaTenant = new MetaTenant().setExternalId(UUID.randomUUID());
        metaTenantRepository.save(metaTenant);
        metaAccountRepository.save(MetaAccount.builder()
                .tenant(metaTenant)
                .businessAccountId("1")
                .channel(WHATSAPP)
                .accessToken("TheAcCeSsToKen")
                .externalId(metaTenant.getExternalId())
                .metaAppId("123321")
                .webhookVerifyToken("the_token")
                .appId("appId")
                .build());
    }

    @Test
    @Transactional
    void shouldDeleteFuturePricing() {
        //given
        Pricing pricingFuture = Pricing.builder()
                .country(new Country(48))
                .businessAccountId("1")
                .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE))
                .schedule(new PricingSchedule(LocalDate.now().plusDays(1), LocalDate.now().plusDays(2)))
                .build();
        Pricing pricingFutureSave = pricingRepository.save(pricingFuture);

        deletePricingUseCase.delete("1", pricingFutureSave.getId()).block();
        assertEquals(Optional.empty(), pricingRepository.findById(pricingFutureSave.getId()));
    }

    @Test
    @Transactional
    void shouldNotDeletePricingStartDayToday() {
        //given
        Pricing pricingFuture = Pricing.builder()
                .country(new Country(48))
                .businessAccountId("1")
                .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE))
                .schedule(new PricingSchedule(LocalDate.now(), LocalDate.now().plusDays(2)))
                .build();
        Pricing pricingFutureSave = pricingRepository.save(pricingFuture);

        deletePricingUseCase.delete("1", pricingFutureSave.getId()).block();
        assertEquals(pricingFutureSave, pricingRepository.findById(pricingFutureSave.getId()).get());
    }

    @Test
    @Transactional
    void shouldModifyPricing() {
        //given
        Pricing pricingActive = Pricing.builder()
                .country(new Country(48))
                .businessAccountId("1")
                .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE))
                .schedule(new PricingSchedule(LocalDate.now().minusDays(1), LocalDate.now().plusDays(3)))
                .build();
        Pricing pricingActiveSave = pricingRepository.save(pricingActive);

        deletePricingUseCase.delete("1", pricingActiveSave.getId()).block();
        Optional<Pricing> changePricing = pricingRepository.findById(pricingActiveSave.getId());
        assertEquals(LocalDate.now(), changePricing.get().getSchedule().endDate());
    }

    @Test
    @Transactional
    void shouldNotDeletePastPricing() {
        //given
        Pricing pricingPast = Pricing.builder()
                .country(new Country(48))
                .businessAccountId("1")
                .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE))
                .schedule(new PricingSchedule(LocalDate.now().minusDays(3), LocalDate.now().minusDays(2)))
                .build();
        Pricing pricingFutureSave = pricingRepository.save(pricingPast);

        deletePricingUseCase.delete("1", pricingFutureSave.getId()).block();
        Optional<Pricing> byId = pricingRepository.findById(pricingFutureSave.getId());
        assertNotNull(byId);
        assertEquals(byId.get().getSchedule().endDate(), pricingFutureSave.getSchedule().endDate());
    }

    @Test
    @Transactional
    void shouldNotDeletePricingWhenEndDateIsNull() {
        // given
        Pricing pricingWithoutEndDate = Pricing.builder()
                .country(new Country(48))
                .businessAccountId("1")
                .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE))
                .schedule(new PricingSchedule(LocalDate.now().minusDays(3), null))
                .build();
        Pricing savedPricing = pricingRepository.save(pricingWithoutEndDate);

        deletePricingUseCase.delete("1", savedPricing.getId()).block();
        assertEquals(pricingRepository.findById(savedPricing.getId()).get().getSchedule().endDate(), LocalDate.now());
    }
}
