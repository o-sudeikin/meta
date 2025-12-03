package com.telxira.smsportal.pricing.core.usecase;


import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaTenant;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaAccountEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaTenantEntityRepository;
import com.telxira.smsportal.pricing.core.model.BanPricingForCountryCommand;
import com.telxira.smsportal.pricing.core.model.BannedCountry;
import com.telxira.smsportal.pricing.core.model.Country;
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

import javax.security.auth.login.AccountNotFoundException;

import java.util.UUID;

import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureTestDatabase(replace = NONE)
@Import(MockedRabbitMqConfig.class)
class BanPricingForCountryUseCaseTest {

    @Autowired
    private BanPricingForCountryUseCase banPricingForCountryUseCase;

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private MetaTenantEntityRepository tenantRepository;

    @Autowired
    private MetaAccountEntityRepository metaAccountRepository;

    @AfterEach
    void tearDown() {
        metaAccountRepository.deleteAll();
        tenantRepository.deleteAll();
    }

    @BeforeEach
    void init() {
        MetaTenant metaTenant = new MetaTenant().setExternalId(UUID.randomUUID());
        tenantRepository.save(metaTenant);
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
    void shouldBanPricingForCountry() throws AccountNotFoundException {
        // given
        var cmd = new BanPricingForCountryCommand(new Country(34), "businessAccountId");

        // when
        var bannedCountryId = banPricingForCountryUseCase.banPricingForCountry(cmd);

        // then
        assertThat(entityManager.find(BannedCountry.class, bannedCountryId))
                .usingRecursiveComparison()
                .ignoringFields("createdAt", "updatedAt")
                .isEqualTo(
                        BannedCountry.builder()
                                .id(bannedCountryId)
                                .country(new Country(34))
                                .businessAccountId("businessAccountId")
                                .build());
    }
}
