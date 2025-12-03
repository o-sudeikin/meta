package com.telxira.smsportal.meta.core.usecase.tenancy;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaTenant;
import com.telxira.smsportal.meta.core.require.MessagingSystem;
import com.telxira.smsportal.meta.outbound.messaging.AMQPConfig;
import com.telxira.smsportal.meta.outbound.persistence.MetaAccountEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaTenantEntityRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.MockBeans;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

import static org.assertj.core.api.Assertions.assertThat;

@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@MockBeans({@MockBean(AMQPConfig.class), @MockBean(MessagingSystem.class)})
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Disabled
class MetaAccountUseCaseTest {

    @Autowired
    private MetaAccountUseCase metaAccountUseCase;

    @Autowired
    private MetaAccountEntityRepository accountEntityRepository;

    @Autowired
    private MetaTenantEntityRepository tenantEntityRepository;

    @AfterEach
    void tearDown() {
        accountEntityRepository.deleteAll();
        tenantEntityRepository.deleteAll();
    }

    @Test
    void shouldGetDefaultAccountForTenant() throws ExecutionException, InterruptedException {
        // given
        var tenantExternalId = UUID.fromString("0427618a-596b-4f61-826b-8d68864440be");
        var tenant = tenantEntityRepository.save(new MetaTenant().setExternalId(tenantExternalId));
        accountEntityRepository.saveAll(
                List.of(
                        new MetaAccount()
                                .tenant(tenant)
                                .channel(ChannelType.WHATSAPP)
                                .businessAccountId("businessAccountId")
                                .accessToken("accessToken")
                                .metaAppId("appId")
                                .webhookVerifyToken("verifyToken")
                                .isDisabled(false)
                                .appId("appId"),
                        new MetaAccount()
                                .tenant(tenant)
                                .channel(ChannelType.WHATSAPP)
                                .businessAccountId("inactiveBusinessAccountId")
                                .accessToken("inactiveAccessToken")
                                .metaAppId("inactiveAppId")
                                .webhookVerifyToken("inactiveVerifyToken")
                                .isDisabled(true)
                                .appId("inactiveAppId")));

        // when
        final var result = metaAccountUseCase.getDefaultForTenant(tenantExternalId);

        // then
        assertThat(result.toFuture().get())
                .usingRecursiveComparison()
                .ignoringFields("id", "tenant.createdAt", "tenant.updatedAt", "createdAt", "updatedAt")
                .isEqualTo(
                        new MetaAccount()
                                .tenant(tenant)
                                .channel(ChannelType.WHATSAPP)
                                .businessAccountId("businessAccountId")
                                .accessToken("accessToken")
                                .metaAppId("appId")
                                .webhookVerifyToken("verifyToken")
                                .isDisabled(false)
                                .appId("appId"));
    }
}