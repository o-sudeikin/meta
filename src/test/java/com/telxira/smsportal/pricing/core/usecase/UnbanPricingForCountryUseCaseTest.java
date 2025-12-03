package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaTenant;
import com.telxira.smsportal.meta.outbound.persistence.MetaAccountEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaTenantEntityRepository;
import com.telxira.smsportal.pricing.core.model.BannedCountry;
import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.UnbanPricingForCountryCommand;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureTestDatabase(replace = NONE)
@Import(MockedRabbitMqConfig.class)
class UnbanPricingForCountryUseCaseTest {

    @Autowired
    private UnbanPricingForCountryUseCase unbanPricingForCountryUseCase;

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private MetaAccountEntityRepository metaAccountRepository;

    @Autowired
    private MetaTenantEntityRepository metaTenantRepository;

    @AfterEach
    void tearDown() {
        metaAccountRepository.deleteAll();
        metaTenantRepository.deleteAll();
    }

    @BeforeEach
    void init() {
        MetaTenant metaTenant = new MetaTenant().setExternalId(UUID.randomUUID());
        metaTenantRepository.save(metaTenant);
        metaAccountRepository.save(MetaAccount.builder()
                .tenant(metaTenant)
                .businessAccountId("businessAccountId")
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
    void shouldUnbanPricingForCountry() {
        // given
        var country = new Country(34);
        var businessAccountId = "businessAccountId";

        // and
        var bannedCountryId = entityManager.merge(
                        BannedCountry.builder()
                                .country(country)
                                .businessAccountId(businessAccountId)
                                .build())
                .getId();

        // and
        var cmd = new UnbanPricingForCountryCommand(country, businessAccountId);

        // when
        unbanPricingForCountryUseCase.unbanPricingForCountry(cmd).subscribe();

        // then
        assertThat(entityManager.find(BannedCountry.class, bannedCountryId)).isNull();
    }

    @Test
    @Transactional
    void shouldSilentlyFailToUnbanPricingForCountryIfNoEntryFound() {
        // given
        var cmd = new UnbanPricingForCountryCommand(new Country(34), "businessAccountId");

        // when-then
        assertThatNoException().isThrownBy(() -> unbanPricingForCountryUseCase.unbanPricingForCountry(cmd).subscribe());
    }
}
