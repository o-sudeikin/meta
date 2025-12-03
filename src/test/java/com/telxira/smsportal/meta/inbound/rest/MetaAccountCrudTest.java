package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.authorization.BackendTokenGenerator;
import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.usecase.ResellerUseCase;
import com.telxira.smsportal.meta.core.vo.ResellerCustomerInfo;
import com.telxira.smsportal.meta.outbound.persistence.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.auditing.AuditingHandler;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@DirtiesContext
@SpringBootTest
@AutoConfigureWebTestClient
@AutoConfigureTestDatabase(replace = NONE)
@Import(MockedRabbitMqConfig.class)
public class MetaAccountCrudTest {

    @Autowired
    private WebTestClient webClient;

    @Autowired
    private MetaTenantEntityRepository tenantRepository;

    @Autowired
    private MetaAccountEntityRepository accountRepository;

    @MockBean
    private DateTimeProvider dateTimeProvider;

    @SpyBean
    private AuditingHandler handler;

    @MockBean
    private ResellerUseCase resellerUseCase;

    @Autowired
    private MetaTargetEntityRepository targetRepository;

    @Autowired
    private MetaMessageEntityRepository messageRepository;

    @Autowired
    private MetaMessageStatusEntityRepository statusRepository;

    @Autowired
    private MetaPhoneNumberEntityRepository metaPhoneNumberEntityRepository;

    @BeforeEach
    void beforeEach() {
        statusRepository.deleteAll();
        messageRepository.deleteAll();
        targetRepository.deleteAll();
        accountRepository.deleteAll();
        tenantRepository.deleteAll();
        handler.setDateTimeProvider(dateTimeProvider);
        tenantRepository.save(new MetaTenant().setExternalId(
                UUID.fromString("00000001-0001-0001-0001-000000000001")));
        tenantRepository.save(new MetaTenant().setExternalId(
                UUID.fromString("00000001-0001-0001-0001-000000000002")));
    }

    @AfterEach
    void tearDown() {
        accountRepository.deleteAll();
        tenantRepository.deleteAll();
    }

    @ParameterizedTest
    @EnumSource(ChannelType.class)
    @WithMockUser(roles = "ADMIN")
    public void shouldCreateWhatsAppAccountAndTenant(ChannelType channelType) {
        // given
        Instant createdDateTime = LocalDateTime.of(2023, 10, 1, 12, 0, 0).toInstant(ZoneOffset.UTC);
        when(dateTimeProvider.getNow()).thenReturn(Optional.of(createdDateTime));

        Assertions.assertFalse(tenantRepository.findByExternalId(UUID.fromString("00000002-0002-0002-0001-000000000001")).isPresent());

        String phoneNumber = UUID.randomUUID().toString();

        // when
        this.webClient
                .post()
                .uri("/api/accounts")
                .contentType(APPLICATION_JSON)
                .bodyValue(String.format("""
                        {
                          "tenantId": "00000002-0002-0002-0001-000000000001",
                          "channel": "%s",
                          "name": "test",
                          "businessAccountId": "ba.id2",
                          "source": "%s",
                          "accessToken": "access token",
                          "webhookVerifyToken": "webhookVerifyToken",
                          "appId": "appId",
                          "metaAppId": "metaAppId",
                          "phoneNumbers": []
                        }
                        """, channelType, phoneNumber))
                .exchange()

                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.businessAccountId").isEqualTo("ba.id2")
                .jsonPath("$.createdAt").isEqualTo(createdDateTime.toString())
                .jsonPath("$.updatedAt").isEqualTo(createdDateTime.toString())
                .jsonPath("$.isDisabled").isEqualTo(false)
                .jsonPath("$.channel").isEqualTo(channelType.name())
                .jsonPath("$.name").isEqualTo("test")
                .jsonPath("$.metaAppId").isEqualTo("metaAppId")
                .jsonPath("$.appId").isEqualTo("appId")
                .jsonPath("$.tenantId").isEqualTo("00000002-0002-0002-0001-000000000001");

        Assertions.assertTrue(tenantRepository.findByExternalId(UUID.fromString("00000002-0002-0002-0001-000000000001")).isPresent());
    }

    @ParameterizedTest
    @EnumSource(ChannelType.class)
    @WithMockUser(roles = "ADMIN")
    public void shouldCreateWhatsAppAccountIfTenantExist(ChannelType channelType) {
        // given
        Instant createdDateTime = LocalDateTime.of(2023, 10, 1, 12, 0, 0).toInstant(ZoneOffset.UTC);
        when(dateTimeProvider.getNow()).thenReturn(Optional.of(createdDateTime));

        Assertions.assertTrue(tenantRepository.findByExternalId(UUID.fromString("00000001-0001-0001-0001-000000000001")).isPresent());

        // when
        this.webClient
                .post()
                .uri("/api/accounts")
                .contentType(APPLICATION_JSON)
                .bodyValue(String.format("""
                                {
                                  "tenantId": "00000001-0001-0001-0001-000000000001",
                                  "channel": "%s",
                                  "name": "test",
                                  "businessAccountId": "ba.id",
                                  "accessToken": "access token",
                                  "webhookVerifyToken": "webhookVerifyToken",
                                  "appId": "appId",
                                  "metaAppId": "metaAppId",
                                  "phoneNumbers": [
                                    {
                                        "isActive": true,
                                        "name": "asdfgasdg",
                                        "phoneNumber": "+48510006250",
                                        "phoneNumberId": "%s"
                                    }
                                  ]
                                }
                        """, channelType, UUID.randomUUID()))
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.businessAccountId").isEqualTo("ba.id")
                .jsonPath("$.createdAt").isEqualTo(createdDateTime.toString())
                .jsonPath("$.updatedAt").isEqualTo(createdDateTime.toString())
                .jsonPath("$.isDisabled").isEqualTo(false)
                .jsonPath("$.channel").isEqualTo(channelType.name())
                .jsonPath("$.name").isEqualTo("test")
                .jsonPath("$.metaAppId").isEqualTo("metaAppId")
                .jsonPath("$.appId").isEqualTo("appId")
                .jsonPath("$.tenantId").isEqualTo("00000001-0001-0001-0001-000000000001");

        Assertions.assertTrue(tenantRepository.findByExternalId(UUID.fromString("00000001-0001-0001-0001-000000000001")).isPresent());
        Assertions.assertEquals(1, metaPhoneNumberEntityRepository.findAllByAccount_businessAccountId("ba.id").size());
    }

    @ParameterizedTest
    @EnumSource(ChannelTypeWB.class)
    @WithMockUser(roles = "ADMIN")
    public void shouldUpdateWhatsAppAccount(ChannelTypeWB channelType) {
        // given
        Instant createdDateTime = LocalDateTime.of(2023, 10, 1, 12, 0, 0).toInstant(ZoneOffset.UTC);
        when(dateTimeProvider.getNow()).thenReturn(Optional.of(createdDateTime));
        var account = accountRepository.save(
                MetaAccount.builder()
                        .tenant(tenantRepository.findAll().get(0))
                        .channel(ChannelType.valueOf(channelType.name()))
                        .name("test")
                        .businessAccountId("1234567")
                        .accessToken("access token")
                        .externalId(UUID.randomUUID())
                        .webhookVerifyToken("webhookVerifyToken")
                        .metaAppId("metaAppId")
                        .appId("appId")
                        .build()
        );

        String phoneNumberId = UUID.randomUUID().toString();
        UUID externalId = UUID.randomUUID();
        metaPhoneNumberEntityRepository.save(
                new MetaPhoneNumber()
                        .account(account)
                        .externalId(externalId)
                        .source(phoneNumberId)
                        .phoneNumber("fake")
                        .name("name")
                        .isActive(false)
        );

        // when
        this.webClient
                .put()
                .uri("/api/accounts/1234567")
                .contentType(APPLICATION_JSON)
                .bodyValue(String.format("""
                                {
                                  "tenantId": "00000001-0001-0001-0001-000000000001",
                                  "channel": "%s",
                                  "name": "update test",
                                  "businessAccountId": "ba.id",
                                  "source": "100001",
                                  "accessToken": "access token",
                                  "webhookVerifyToken": "webhookVerifyToken",
                                  "appId": "appId",
                                  "metaAppId": "metaAppId",
                                  "phoneNumbers": [    {
                                                         "businessAccountId": "1234567",
                                                         "externalId": "%s",
                                                         "phoneNumberId": "%s",
                                                         "phoneNumber": "faske",
                                                         "name": "name",
                                                         "isActive": true
                                                       },
                                                       {
                                                         "isActive": false,
                                                         "name": "test2",
                                                         "phoneNumber": "+48510000623",
                                                         "phoneNumberId": "123464345676541234"
                                                       }
                                  ]
                                }
                        """, channelType, externalId, phoneNumberId))
                .exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.businessAccountId").isEqualTo("1234567")
                .jsonPath("$.createdAt").isEqualTo(createdDateTime.toString())
                .jsonPath("$.updatedAt").isEqualTo(createdDateTime.toString())
                .jsonPath("$.isDisabled").isEqualTo(false)
                .jsonPath("$.channel").isEqualTo(channelType.name())
                .jsonPath("$.name").isEqualTo("update test")
                .jsonPath("$.appId").isEqualTo("appId")
                .jsonPath("$.metaAppId").isEqualTo("metaAppId")
                .jsonPath("$.tenantId").isEqualTo("00000001-0001-0001-0001-000000000001");

        Assertions.assertEquals(2, metaPhoneNumberEntityRepository.findAllByAccount_businessAccountId("1234567").size());

    }


    @ParameterizedTest
    @EnumSource(ChannelType.class)
    @WithMockUser(roles = "ADMIN")
    public void shouldGetWhatsAppAccount(ChannelType channelType) {
        // given
        Instant createdDateTime = LocalDateTime.of(2023, 10, 1, 12, 0, 0).toInstant(ZoneOffset.UTC);
        when(dateTimeProvider.getNow()).thenReturn(Optional.of(createdDateTime));
        createAccount(channelType);

        // when
        this.webClient
                .get()
                .uri("/api/accounts/1234567")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.businessAccountId").isEqualTo("1234567")
                .jsonPath("$.createdAt").isEqualTo(createdDateTime.toString())
                .jsonPath("$.updatedAt").isEqualTo(createdDateTime.toString())
                .jsonPath("$.isDisabled").isEqualTo(false)
                .jsonPath("$.channel").isEqualTo(channelType.name())
                .jsonPath("$.name").isEqualTo("test")
                .jsonPath("$.appId").isEqualTo("appId")
                .jsonPath("$.metaAppId").isEqualTo("metaAppId")
                .jsonPath("$.tenantId").isEqualTo("00000001-0001-0001-0001-000000000001")
                .jsonPath("$.phoneNumbers").isArray()
                .jsonPath("$.phoneNumbers[0].businessAccountId").isEqualTo("1234567")
                .jsonPath("$.phoneNumbers[0].phoneNumber").isEqualTo("fake")
                .jsonPath("$.phoneNumbers[0].name").isEqualTo("name")
                .jsonPath("$.phoneNumbers[0].isActive").isEqualTo(false)
                .jsonPath("$.phoneNumbers[0].externalId").exists()
                .jsonPath("$.phoneNumbers[0].phoneNumberId").exists();

    }

    @ParameterizedTest
    @EnumSource(ChannelType.class)
    @WithMockUser
    public void shouldListWhatsAppAccountForTenant(ChannelType channelType) {
        // given
        Instant createdDateTime = LocalDateTime.of(2023, 10, 1, 12, 0, 0).toInstant(ZoneOffset.UTC);
        when(dateTimeProvider.getNow()).thenReturn(Optional.of(createdDateTime));
        createAccount(channelType);
        createAccountDiffTenant(channelType);

        // when
        this.webClient
                .get()
                .uri("/api/tenants/00000001-0001-0001-0001-000000000001/accounts?page=0&size=200")
                .exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody()
                .json(String.format("""
                        {
                          "content": [
                            {
                              "id": "1234567",
                              "businessAccountId": "1234567",
                              "createdAt": "%s",
                              "updatedAt": "%s",
                              "isDisabled": false,
                              "channel": "%s",
                              "name": "test",
                              "appId": "appId",
                              "metaAppId": "metaAppId",
                              "tenantId": "00000001-0001-0001-0001-000000000001",
                              "phoneNumbers": [
                                {
                                  "businessAccountId": "1234567",
                                  "phoneNumber": "fake",
                                  "name": "name",
                                  "isActive": false
                                }
                              ]
                            }
                          ]
                        }
                        """, createdDateTime, createdDateTime, channelType), false);

    }

    @ParameterizedTest
    @EnumSource(ChannelType.class)
    public void shouldListWhatsAppAccount(ChannelType channelType) {
        // given
        Instant createdDateTime = LocalDateTime.of(2023, 10, 1, 12, 0, 0).toInstant(ZoneOffset.UTC);
        when(dateTimeProvider.getNow()).thenReturn(Optional.of(createdDateTime));
        MetaAccount account = createAccount(channelType);
        MetaAccount account2 = createAccountDiffTenant(channelType);
        String jwtToken = BackendTokenGenerator.createAdminTokenWithAppId("userName", "appId");

        ResellerCustomerInfo resellerInfo = mock(ResellerCustomerInfo.class);

        when(resellerUseCase.getResellerInfo(any())).thenReturn(resellerInfo);
        when(resellerInfo.isReseller()).thenReturn(true);
        when(resellerInfo.customerIds()).thenReturn(List.of(account.tenant().getExternalId(), account2.tenant().getExternalId()));
        // when
        this.webClient
                .get()
                .uri("/api/accounts?page=0&size=200")
                .header("Authorization", "Bearer " + jwtToken)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.content[0].businessAccountId").isEqualTo("1234567")
                .jsonPath("$.content[0].createdAt").isEqualTo(createdDateTime.toString())
                .jsonPath("$.content[0].updatedAt").isEqualTo(createdDateTime.toString())
                .jsonPath("$.content[0].isDisabled").isEqualTo(false)
                .jsonPath("$.content[0].channel").isEqualTo(channelType.name())
                .jsonPath("$.content[0].name").isEqualTo("test")
                .jsonPath("$.content[0].appId").isEqualTo("appId")
                .jsonPath("$.content[0].metaAppId").isEqualTo("metaAppId")
                .jsonPath("$.content[0].tenantId").value(s -> assertThat(s).isEqualTo("00000001-0001-0001-0001-000000000001"))

                .jsonPath("$.content[1].businessAccountId").isEqualTo("ba.id2")
                .jsonPath("$.content[1].createdAt").isEqualTo(createdDateTime.toString())
                .jsonPath("$.content[1].updatedAt").isEqualTo(createdDateTime.toString())
                .jsonPath("$.content[1].isDisabled").isEqualTo(false)
                .jsonPath("$.content[1].channel").isEqualTo(channelType.name())
                .jsonPath("$.content[1].name").isEqualTo("test")
                .jsonPath("$.content[1].appId").isEqualTo("appId")
                .jsonPath("$.content[1].metaAppId").isEqualTo("metaAppId")
                .jsonPath("$.content[1].tenantId").value(s -> assertThat(s).isEqualTo("00000001-0001-0001-0001-000000000002"))

                .jsonPath("$.pageable.pageNumber").isEqualTo(0)
                .jsonPath("$.pageable.pageSize").isEqualTo(200)
                .jsonPath("$.pageable.sort.empty").isEqualTo(true)
                .jsonPath("$.pageable.sort.unsorted").isEqualTo(true)
                .jsonPath("$.pageable.sort.sorted").isEqualTo(false)
                .jsonPath("$.pageable.offset").isEqualTo(0)
                .jsonPath("$.pageable.paged").isEqualTo(true)
                .jsonPath("$.pageable.unpaged").isEqualTo(false)
                .jsonPath("$.last").isEqualTo(true)
                .jsonPath("$.totalPages").isEqualTo(1)
                .jsonPath("$.totalElements").isEqualTo(2)
                .jsonPath("$.first").isEqualTo(true)
                .jsonPath("$.number").isEqualTo(0)
                .jsonPath("$.sort.empty").isEqualTo(true)
                .jsonPath("$.sort.unsorted").isEqualTo(true)
                .jsonPath("$.sort.sorted").isEqualTo(false)
                .jsonPath("$.size").isEqualTo(200)
                .jsonPath("$.numberOfElements").isEqualTo(2)
                .jsonPath("$.empty").isEqualTo(false);
    }

    @Test
    public void shouldNotListWhatsAppAccountForDifferentAppId() {
        Instant createdDateTime = LocalDateTime.of(2023, 10, 1, 12, 0, 0).toInstant(ZoneOffset.UTC);
        when(dateTimeProvider.getNow()).thenReturn(Optional.of(createdDateTime));
        ResellerCustomerInfo mockResellerInfo = mock(ResellerCustomerInfo.class);
        when(mockResellerInfo.isReseller()).thenReturn(true);
        when(resellerUseCase.getResellerInfo(any())).thenReturn(mockResellerInfo);
        String jwtToken = BackendTokenGenerator.createAdminTokenWithAppId("userName", "appId_2");

        // when
        this.webClient
                .get()
                .uri("/api/accounts?page=0&size=200")
                .header("Authorization", "Bearer " + jwtToken)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody()
                .json("""
                        {
                          "content": [],
                          "pageable": {
                            "pageNumber": 0,
                            "pageSize": 200,
                            "sort": {
                              "empty": true,
                              "unsorted": true,
                              "sorted": false
                            },
                            "offset": 0,
                            "paged": true,
                            "unpaged": false
                          },
                          "last": true,
                          "totalPages": 0,
                          "totalElements": 0,
                          "first": true,
                          "number": 0,
                          "sort": {
                            "empty": true,
                            "unsorted": true,
                            "sorted": false
                          },
                          "size": 200,
                          "numberOfElements": 0,
                          "empty": true
                        }
                        """, true);
    }


    @ParameterizedTest
    @EnumSource(ChannelType.class)
    @WithMockUser(roles = "ADMIN")
    public void shouldDisableAndEnableWhatsAppAccount(ChannelType channelType) {
        // given
        Instant createdDateTime = LocalDateTime.of(2023, 10, 1, 12, 0, 0).toInstant(ZoneOffset.UTC);
        when(dateTimeProvider.getNow()).thenReturn(Optional.of(createdDateTime));
        createAccount(channelType);

        // when - disable
        this.webClient
                .put()
                .uri("/api/accounts/1234567/disable")
                .contentType(APPLICATION_JSON)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.businessAccountId").isEqualTo("1234567")
                .jsonPath("$.createdAt").isEqualTo(createdDateTime.toString())
                .jsonPath("$.updatedAt").isEqualTo(createdDateTime.toString())
                .jsonPath("$.isDisabled").isEqualTo(true)
                .jsonPath("$.channel").isEqualTo(channelType.name())
                .jsonPath("$.name").isEqualTo("test")
                .jsonPath("$.appId").isEqualTo("appId")
                .jsonPath("$.metaAppId").isEqualTo("metaAppId")
                .jsonPath("$.tenantId").isEqualTo("00000001-0001-0001-0001-000000000001");

        // when - enable
        this.webClient
                .put()
                .uri("/api/accounts/1234567/enable")
                .contentType(APPLICATION_JSON)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.businessAccountId").isEqualTo("1234567")
                .jsonPath("$.createdAt").isEqualTo(createdDateTime.toString())
                .jsonPath("$.updatedAt").isEqualTo(createdDateTime.toString())
                .jsonPath("$.isDisabled").isEqualTo(false)
                .jsonPath("$.channel").isEqualTo(channelType.name())
                .jsonPath("$.name").isEqualTo("test")
                .jsonPath("$.appId").isEqualTo("appId")
                .jsonPath("$.metaAppId").isEqualTo("metaAppId")
                .jsonPath("$.tenantId").isEqualTo("00000001-0001-0001-0001-000000000001");
    }

    @ParameterizedTest
    @EnumSource(ChannelType.class)
    @WithMockUser(roles = "ADMIN")
    public void shouldDeleteWhatsAppAccount(ChannelType channelType) {
        //given
        Instant createdDateTime = LocalDateTime.of(2023, 10, 1, 12, 0, 0).toInstant(ZoneOffset.UTC);
        when(dateTimeProvider.getNow()).thenReturn(Optional.of(createdDateTime));
        createAccount(channelType);

        //when
        this.webClient
                .delete()
                .uri("/api/accounts/00000001-2222-2222-2222-000000000222")
                .exchange()
                // then
                .expectStatus().isNoContent();
    }

    private MetaAccount createAccount(ChannelType channel) {
        var account = accountRepository.save(
                MetaAccount.builder()
                        .tenant(tenantRepository.findAll().get(0))
                        .channel(channel)
                        .name("test")
                        .businessAccountId("1234567")
                        .accessToken("access token")
                        .externalId(UUID.randomUUID())
                        .webhookVerifyToken("webhookVerifyToken")
                        .metaAppId("metaAppId")
                        .appId("appId")
                        .build()
        );

        metaPhoneNumberEntityRepository.save(
                new MetaPhoneNumber()
                        .account(account)
                        .externalId(UUID.randomUUID())
                        .source(UUID.randomUUID().toString())
                        .phoneNumber("fake")
                        .name("name")
        );
        return account;
    }

    private MetaAccount createAccountDiffTenant(ChannelType channel) {
        var account = accountRepository.save(
                MetaAccount.builder()
                        .tenant(tenantRepository.findAll().get(1))
                        .channel(channel)
                        .name("test")
                        .businessAccountId("ba.id2")
                        .accessToken("access token")
                        .externalId(UUID.randomUUID())
                        .webhookVerifyToken("webhookVerifyToken")
                        .metaAppId("metaAppId")
                        .appId("appId")
                        .build()
        );

        metaPhoneNumberEntityRepository.save(
                new MetaPhoneNumber()
                        .account(account)
                        .externalId(UUID.randomUUID())
                        .source(UUID.randomUUID().toString())
                        .name("fake")
                        .phoneNumber("fake")
        );
        return account;
    }

}
