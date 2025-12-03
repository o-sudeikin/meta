package com.telxira.smsportal.meta.core.usecase.tenancy;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.FeatureFlag;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaTenant;
import com.telxira.smsportal.meta.core.require.MessagingSystem;
import com.telxira.smsportal.meta.outbound.messaging.AMQPConfig;
import com.telxira.smsportal.meta.outbound.persistence.MetaAccountEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaTenantEntityRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.MockBeans;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@MockBeans({@MockBean(AMQPConfig.class), @MockBean(MessagingSystem.class)})
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Disabled
class MetaTenantConfigGetUseCaseTest {
    private static final UUID TENANT_EXTERNAL_ID_WITH_ACTIVE_ACCOUNT = UUID.randomUUID();
    private static final UUID TENANT_EXTERNAL_ID_WITHOUT_ACTIVE_ACCOUNT = UUID.randomUUID();

    @Autowired
    private MetaTenantEntityRepository tenantRepository;

    @Autowired
    private MetaAccountEntityRepository accountRepository;

    @Autowired
    private MetaTenantConfigGetUseCase tenantConfigGetUseCase;

    @BeforeEach
    void setUp() {
        var tenantWithActiveAccount = tenantRepository.save(
                new MetaTenant()
                        .setExternalId(TENANT_EXTERNAL_ID_WITH_ACTIVE_ACCOUNT)
        );

        accountRepository.save(
                new MetaAccount()
                        .tenant(tenantWithActiveAccount)
                        .channel(ChannelType.WHATSAPP)
                        .businessAccountId("ba.id")
                        .accessToken("TheAcCeSsToKen")
                        .metaAppId("123321")
                        .webhookVerifyToken("the_token")
                        .isDisabled(false)
                        .appId("appId")
        );

        tenantRepository.save(
                new MetaTenant()
                        .setExternalId(TENANT_EXTERNAL_ID_WITHOUT_ACTIVE_ACCOUNT)
        );
    }

    @AfterEach
    void tearDown() {
        accountRepository.deleteAll();
        tenantRepository.deleteAll();
    }

    @Test
    void shouldReturnFeatureFlagMapWithTruthyValuesWhenTenantHasAnyActiveAccount() {
        final var result = tenantConfigGetUseCase.getByTenantExternalId(TENANT_EXTERNAL_ID_WITH_ACTIVE_ACCOUNT);

        assertThat(result).isNotNull();
        assertThat(result.featureFlags())
                .containsEntry(FeatureFlag.ACTIVE, Boolean.TRUE)
                .containsEntry(FeatureFlag.ONE_TO_ONE, Boolean.TRUE)
                .containsEntry(FeatureFlag.CAMPAIGN, Boolean.TRUE);
    }

    @Test
    void shouldReturnFeatureFlagMapWithFalsyValuesWhenTenantDoesNotHaveAnyActiveAccount() {
        final var result = tenantConfigGetUseCase.getByTenantExternalId(TENANT_EXTERNAL_ID_WITHOUT_ACTIVE_ACCOUNT);

        assertThat(result).isNotNull();
        assertThat(result.featureFlags())
                .containsEntry(FeatureFlag.ACTIVE, Boolean.FALSE)
                .containsEntry(FeatureFlag.ONE_TO_ONE, Boolean.FALSE)
                .containsEntry(FeatureFlag.CAMPAIGN, Boolean.FALSE);
    }
}