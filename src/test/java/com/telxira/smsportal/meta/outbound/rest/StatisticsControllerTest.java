package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.meta.MockedAuditingEntityListenerConfig;
import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.authorization.BackendTokenGenerator;
import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.MetaMessageStatus;
import com.telxira.smsportal.meta.core.model.message.WhatsAppMessageConversation;
import com.telxira.smsportal.meta.core.model.message.typed.*;
import com.telxira.smsportal.meta.expose.ConversationCategory;
import com.telxira.smsportal.meta.expose.StatusType;
import com.telxira.smsportal.meta.outbound.persistence.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.shaded.org.awaitility.Awaitility;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.UUID;

import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static com.telxira.smsportal.meta.core.model.MessageDirection.INCOMING;
import static com.telxira.smsportal.meta.core.model.MessageDirection.OUTGOING;
import static com.telxira.smsportal.meta.expose.ConversationCategory.SERVICE;
import static com.telxira.smsportal.meta.expose.ConversationCategory.UTILITY;
import static com.telxira.smsportal.meta.expose.StatusType.*;
import static java.time.Instant.parse;
import static java.time.ZoneOffset.UTC;
import static java.util.UUID.randomUUID;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@SpringBootTest
@AutoConfigureWebTestClient
@AutoConfigureTestDatabase(replace = NONE)
@Import({
        MockedRabbitMqConfig.class,
        MockedAuditingEntityListenerConfig.class
})
@DirtiesContext
class StatisticsControllerTest {

    @Autowired
    private WebTestClient webClient;

    @Autowired
    private MetaTenantEntityRepository tenantRepository;

    @Autowired
    private MetaAccountEntityRepository accountRepository;

    @Autowired
    private MetaTargetEntityRepository targetRepository;

    @Autowired
    private MetaMessageEntityRepository messageRepository;

    @Autowired
    private MetaMessageStatusEntityRepository statusRepository;

    @MockBean
    private DateTimeProvider dateTimeProvider;
    @Autowired
    private MetaPhoneNumberEntityRepository metaPhoneNumberEntityRepository;

    @AfterEach
    void tearDown() {
        statusRepository.deleteAll();
        messageRepository.deleteAll();
        targetRepository.deleteAll();
        accountRepository.deleteAll();
        tenantRepository.deleteAll();
    }

    @Test
    void shouldCountConversations() {
        // given
        UUID externalId = randomUUID();
        var tenant = tenantRepository.save(new MetaTenant().setExternalId(externalId));
        var account = accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(WHATSAPP)
                        .businessAccountId(String.valueOf(externalId))
                        .accessToken("TheAcCeSsToKen")
                        .metaAppId("123321")
                        .externalId(UUID.randomUUID())
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );
        var phoneNumber = metaPhoneNumberEntityRepository.save(
                new MetaPhoneNumber()
                        .account(account)
                        .externalId(externalId)
                        .source("3142592194847")
                        .name("fake")
                        .phoneNumber("fake")
        );

        var target1 = targetWithPhoneNumber(phoneNumber, "+48111222333", 48);
        var target2 = targetWithPhoneNumber(phoneNumber, "+48222333444", 48);
        var target3 = targetWithPhoneNumber(phoneNumber, "+44333444555", 44);

        String jwtToken = BackendTokenGenerator
                .createUserTokenWithAppId("userName", "appId", account.businessAccountId());

        // info: message with duplicated status will not be counted twice
        var duplicatedStatusIsHandledProperly =
                delivered(outgoingText(target1, READ), "2023-10-31T11:41:55.072413Z", service("target-1-conv-1"));
        statusRepository.save(duplicatedStatusIsHandledProperly);
        statusRepository.save(duplicatedStatusIsHandledProperly);

        // info: will be counted normally
        statusRepository.save(
                delivered(outgoingText(target1, READ), "2023-10-01T13:41:55.072413Z", service("target-1-conv-2")));

        // info: message without delivered status will not be counted
        statusRepository.save(
                sent(outgoingImage(target1, SENT), "2023-10-02T13:41:55.072413Z", service("target-1-conv-3")));

        // info: conversation started earlier will not be counted
        statusRepository.save(
                delivered(outgoingText(target2, READ), "2023-09-30T11:41:55.072413Z", service("target-2-conv-1")));
        statusRepository.save(
                delivered(outgoingImage(target2, READ), "2023-10-01T11:41:55.072413Z", service("target-2-conv-1")));

        // info: incoming message will not be counted
        statusRepository.save(
                delivered(incomingText(target2), "2023-10-01T11:41:55.072413Z", service("target-2-conv-2")));

        // info: will be counted normally
        statusRepository.save(
                delivered(outgoingText(target3, READ), "2023-10-01T11:41:55.072413Z", service("target-3-conv-1")));
        statusRepository.save(
                delivered(outgoingText(target3, READ), "2023-10-03T11:41:55.072413Z", service("target-3-conv-2")));
        statusRepository.save(
                delivered(outgoingImage(target3, READ), "2023-10-05T11:41:55.072413Z", service("target-3-conv-3")));
        statusRepository.save(
                delivered(outgoingText(target3, READ), "2023-10-07T11:41:55.072413Z", utility("target-3-conv-4")));

        this.webClient
                // when
                .get().uri(
                        "/api/accounts/{businessAccountId}/statistics/conversations?from={from}&to={to}",
                        account.businessAccountId(), "2023-10-01", "2023-10-31"
                )
                .header("Authorization", "Bearer " + jwtToken)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody().json("""
                        [
                            {
                                "day": "2023-10-01",
                                "countryCode": 48,
                                "category": "service",
                                "count": 2
                            },
                            {
                                "day": "2023-10-01",
                                "countryCode": 44,
                                "category": "service",
                                "count": 1
                            },
                            {
                                "day": "2023-10-03",
                                "countryCode": 44,
                                "category": "service",
                                "count": 1
                            },
                            {
                                "day": "2023-10-05",
                                "countryCode": 44,
                                "category": "service",
                                "count": 1
                            },
                            {
                                "day": "2023-10-07",
                                "countryCode": 44,
                                "category": "utility",
                                "count": 1
                            },
                            {
                                "day": "2023-10-31",
                                "countryCode": 48,
                                "category": "service",
                                "count": 1
                            }
                        ]
                        """, true);
    }

    @Test
    void shouldCountWhatsAppMessages() {
        // given
        UUID externalId = randomUUID();

        var tenant = tenantRepository.save(new MetaTenant().setExternalId(externalId));
        var account = accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(WHATSAPP)
                        .businessAccountId(String.valueOf(externalId))
                        .accessToken("TheAcCeSsToKen")
                        .externalId(UUID.randomUUID())
                        .metaAppId("123321")
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );
        var phoneNumber = metaPhoneNumberEntityRepository.save(
                new MetaPhoneNumber()
                        .account(account)
                        .externalId(externalId)
                        .source("31425922")
                        .name("fake")
                        .phoneNumber("fake")
        );

        String jwtToken = BackendTokenGenerator
                .createUserTokenWithAppId("userName", "appId", account.businessAccountId());

        var target1 = targetWithPhoneNumber(phoneNumber, "+48111222333", 48);
        var target2 = targetWithPhoneNumber(phoneNumber, "+48222333444", 48);
        var target3 = targetWithPhoneNumber(phoneNumber, "+44333444555", 44);

        /// TEXT

        // info: will be skipped as out of date range
        statusRepository.save(
                delivered(outgoingText(target1, READ), "2023-09-09T13:41:55.072413Z", service("target-1-conv-1")));

        // info: will be counted normally
        statusRepository.save(
                delivered(outgoingText(target1, READ), "2023-10-10T13:41:55.072413Z", service("target-1-conv-2")));

        // info: message with duplicated status will not be counted twice
        var duplicatedStatusIsHandledProperly =
                delivered(outgoingText(target1, READ), "2023-10-11T11:41:55.072413Z", service("target-1-conv-3"));
        statusRepository.save(duplicatedStatusIsHandledProperly);
        statusRepository.save(duplicatedStatusIsHandledProperly);

        // info: message without delivered status will not be counted
        statusRepository.save(
                sent(outgoingText(target1, SENT), "2023-10-12T13:41:55.072413Z", service("target-1-conv-4")));

        // info: will be counted normally
        statusRepository.save(
                delivered(outgoingText(target2, READ), "2023-10-13T11:41:55.072413Z", service("target-2-conv-1")));
        statusRepository.save(
                delivered(outgoingText(target2, READ), "2023-10-14T11:41:55.072413Z", service("target-2-conv-2")));
        statusRepository.save(
                delivered(outgoingText(target3, READ), "2023-10-15T11:41:55.072413Z", utility("target-2-conv-3")));
        statusRepository.save(
                delivered(outgoingText(target3, READ), "2023-10-16T11:41:55.072413Z", service("target-2-conv-4")));
        statusRepository.save(
                delivered(outgoingText(target3, READ), "2023-10-17T11:41:55.072413Z", service("target-2-conv-5")));

        // info: will be skipped as out of date range
        statusRepository.save(
                delivered(outgoingText(target3, READ), "2023-11-18T13:41:55.072413Z", service("target-3-conv-1")));

        /// IMAGE
        statusRepository.save(
                delivered(outgoingImage(target1, READ), "2023-10-10T13:41:55.072413Z", service("target-1-conv-11")));
        statusRepository.save(
                delivered(outgoingImage(target2, READ), "2023-10-12T13:41:55.072413Z", service("target-2-conv-12")));
        statusRepository.save(
                delivered(outgoingImage(target2, READ), "2023-10-13T13:41:55.072413Z", utility("target-2-conv-13")));
        statusRepository.save(
                delivered(outgoingImage(target3, READ), "2023-10-17T13:41:55.072413Z", service("target-3-conv-14")));

        /// VIDEO
        statusRepository.save(
                delivered(outgoingVideo(target1), "2023-10-15T13:41:55.072413Z", service("target-1-conv-21")));
        statusRepository.save(
                delivered(outgoingVideo(target2), "2023-10-16T13:41:55.072413Z", utility("target-2-conv-22")));
        statusRepository.save(
                delivered(outgoingVideo(target3), "2023-10-17T13:41:55.072413Z", service("target-3-conv-23")));

        /// DOCUMENT
        statusRepository.save(
                delivered(outgoingDocument(target3), "2023-10-11T13:41:55.072413Z", service("target-3-conv-31")));
        statusRepository.save(
                delivered(outgoingDocument(target2), "2023-10-12T13:41:55.072413Z", service("target-2-conv-32")));
        statusRepository.save(
                delivered(outgoingDocument(target1), "2023-10-13T13:41:55.072413Z", service("target-1-conv-33")));
        statusRepository.save(
                delivered(outgoingDocument(target3), "2023-10-14T13:41:55.072413Z", utility("target-3-conv-34")));
        statusRepository.save(
                delivered(outgoingDocument(target2), "2023-10-15T13:41:55.072413Z", service("target-2-conv-35")));
        statusRepository.save(
                delivered(outgoingDocument(target1), "2023-10-16T13:41:55.072413Z", service("target-1-conv-36")));

        /// LOCATION
        statusRepository.save(
                delivered(outgoingLocation(target1), "2023-10-15T13:41:55.072413Z", service("target-1-conv-41")));

        /// INTERACTIVE
        statusRepository.save(
                delivered(outgoingInteractive(target2), "2023-10-13T13:41:55.072413Z", service("target-2-conv-51")));
        statusRepository.save(
                delivered(outgoingInteractive(target2), "2023-10-14T13:41:55.072413Z", service("target-2-conv-52")));
        statusRepository.save(
                delivered(outgoingInteractive(target2), "2023-10-15T13:41:55.072413Z", utility("target-2-conv-53")));

        this.webClient
                // when
                .get().uri(
                        "/api/accounts/{accountExternalId}/statistics/messages?from={from}&to={to}",
                        account.businessAccountId(), "2023-10-01", "2023-10-31"
                )
                .header("Authorization", "Bearer " + jwtToken)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody().json("""
                        [
                            {
                                "day": "2023-10-10",
                                "hour": 13,
                                "countryCode": 48,
                                "category": "service",
                                "count": 2
                            },
                            {
                                "day": "2023-10-11",
                                "hour": 11,
                                "countryCode": 48,
                                "category": "service",
                                "count": 1
                            },
                            {
                                "day": "2023-10-11",
                                "hour": 13,
                                "countryCode": 44,
                                "category": "service",
                                "count": 1
                            },
                            {
                                "day": "2023-10-12",
                                "hour": 13,
                                "countryCode": 48,
                                "category": "service",
                                "count": 2
                            },
                            {
                                "day": "2023-10-13",
                                "hour": 11,
                                "countryCode": 48,
                                "category": "service",
                                "count": 1
                            },
                            {
                                "day": "2023-10-13",
                                "hour": 13,
                                "countryCode": 48,
                                "category": "service",
                                "count": 2
                            },
                            {
                                "day": "2023-10-13",
                                "hour": 13,
                                "countryCode": 48,
                                "category": "utility",
                                "count": 1
                            },
                            {
                                "day": "2023-10-14",
                                "hour": 11,
                                "countryCode": 48,
                                "category": "service",
                                "count": 1
                            },
                            {
                                "day": "2023-10-14",
                                "hour": 13,
                                "countryCode": 48,
                                "category": "service",
                                "count": 1
                            },
                            {
                                "day": "2023-10-14",
                                "hour": 13,
                                "countryCode": 44,
                                "category": "utility",
                                "count": 1
                            },
                            {
                                "day": "2023-10-15",
                                "hour": 11,
                                "countryCode": 44,
                                "category": "utility",
                                "count": 1
                            },
                            {
                                "day": "2023-10-15",
                                "hour": 13,
                                "countryCode": 48,
                                "category": "service",
                                "count": 3
                            },
                            {
                                "day": "2023-10-15",
                                "hour": 13,
                                "countryCode": 48,
                                "category": "utility",
                                "count": 1
                            },
                            {
                                "day": "2023-10-16",
                                "hour": 11,
                                "countryCode": 44,
                                "category": "service",
                                "count": 1
                            },
                            {
                                "day": "2023-10-16",
                                "hour": 13,
                                "countryCode": 48,
                                "category": "service",
                                "count": 1
                            },
                            {
                                "day": "2023-10-16",
                                "hour": 13,
                                "countryCode": 48,
                                "category": "utility",
                                "count": 1
                            },
                            {
                                "day": "2023-10-17",
                                "hour": 11,
                                "countryCode": 44,
                                "category": "service",
                                "count": 1
                            },
                            {
                                "day": "2023-10-17",
                                "hour": 13,
                                "countryCode": 44,
                                "category": "service",
                                "count": 2
                            }
                        ]
                        """, true);
    }

    @ParameterizedTest
    @EnumSource(value = ChannelType.class, names = {"MESSENGER"})
    void shouldCountMessengerAndInstagramMessages(ChannelType channel) {
        // given
        UUID tenantExternalId = UUID.randomUUID();
        UUID accountExternalId = UUID.randomUUID();
        UUID phoneExternalId = UUID.randomUUID();

        System.out.println("Tenant " + tenantExternalId);
        System.out.println("Account " + accountExternalId);
        System.out.println("Phone " + phoneExternalId);
        var tenant = tenantRepository.save(
                new MetaTenant()
                        .setExternalId(tenantExternalId)
        );

        var account = accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(channel)
                        .businessAccountId(String.valueOf(accountExternalId))
                        .accessToken("TheAcCeSsToKen")
                        .metaAppId("123321")
                        .externalId(tenantExternalId)
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );
        var phoneNumber = metaPhoneNumberEntityRepository.save(
                new MetaPhoneNumber()
                        .account(account)
                        .externalId(phoneExternalId)
                        .source("3142592" + randomUUID().toString().substring(0, 3))
                        .name("fake")
                        .phoneNumber("fake")
        );

        var target1 = targetWithDestination(phoneNumber, "7252162572762156251");
        var target2 = targetWithDestination(phoneNumber, "7753452522752156284");
        var target3 = targetWithDestination(phoneNumber, "9224512578762956095");

        String jwtToken = BackendTokenGenerator
                .createUserTokenWithAppId("userName", "appId", String.valueOf(tenantExternalId));

        /// TEXT

        // info: will be skipped as out of date range
        statusRepository.save(
                delivered(outgoingText(target1, READ), "2023-09-09T13:41:55.072413Z", null));

        // info: will be counted normally
        statusRepository.save(
                delivered(outgoingText(target1, READ), "2023-10-10T13:41:55.072413Z", null));

        // info: message with duplicated status will not be counted twice
        var duplicatedStatusIsHandledProperly =
                delivered(outgoingText(target1, READ), "2023-10-11T11:41:55.072413Z", null);
        statusRepository.save(duplicatedStatusIsHandledProperly);
        statusRepository.save(duplicatedStatusIsHandledProperly);

        // info: message without delivered status will not be counted
        statusRepository.save(
                sent(outgoingText(target1, SENT), "2023-10-12T13:41:55.072413Z", null));

        // info: will be counted normally
        statusRepository.save(
                delivered(outgoingText(target2, READ), "2023-10-13T11:41:55.072413Z", null));
        statusRepository.save(
                delivered(outgoingText(target2, READ), "2023-10-14T11:41:55.072413Z", null));
        statusRepository.save(
                delivered(outgoingText(target3, READ), "2023-10-15T11:41:55.072413Z", null));
        statusRepository.save(
                delivered(outgoingText(target3, READ), "2023-10-16T11:41:55.072413Z", null));
        statusRepository.save(
                delivered(outgoingText(target3, READ), "2023-10-17T11:41:55.072413Z", null));

        // info: will be skipped as out of date range
        statusRepository.save(
                delivered(outgoingText(target3, READ), "2023-11-18T13:41:55.072413Z", null));

        /// IMAGE
        statusRepository.save(
                delivered(outgoingImage(target1, READ), "2023-10-10T13:41:55.072413Z", null));
        statusRepository.save(
                delivered(outgoingImage(target2, READ), "2023-10-12T13:41:55.072413Z", null));
        statusRepository.save(
                delivered(outgoingImage(target2, READ), "2023-10-13T13:41:55.072413Z", null));
        statusRepository.save(
                delivered(outgoingImage(target3, READ), "2023-10-17T13:41:55.072413Z", null));

        /// VIDEO
        statusRepository.save(
                delivered(outgoingVideo(target1), "2023-10-15T13:41:55.072413Z", null));
        statusRepository.save(
                delivered(outgoingVideo(target2), "2023-10-16T13:41:55.072413Z", null));
        statusRepository.save(
                delivered(outgoingVideo(target3), "2023-10-17T13:41:55.072413Z", null));

        /// DOCUMENT
        statusRepository.save(
                delivered(outgoingDocument(target3), "2023-10-11T13:41:55.072413Z", null));
        statusRepository.save(
                delivered(outgoingDocument(target2), "2023-10-12T13:41:55.072413Z", null));
        statusRepository.save(
                delivered(outgoingDocument(target1), "2023-10-13T13:41:55.072413Z", null));
        statusRepository.save(
                delivered(outgoingDocument(target3), "2023-10-14T13:41:55.072413Z", null));
        statusRepository.save(
                delivered(outgoingDocument(target2), "2023-10-15T13:41:55.072413Z", null));
        statusRepository.save(
                delivered(outgoingDocument(target1), "2023-10-16T13:41:55.072413Z", null));

        /// LOCATION
        statusRepository.save(
                delivered(outgoingLocation(target1), "2023-10-15T13:41:55.072413Z", null));

        /// INTERACTIVE
        statusRepository.save(
                delivered(outgoingInteractive(target2), "2023-10-13T13:41:55.072413Z", null));
        statusRepository.save(
                delivered(outgoingInteractive(target2), "2023-10-14T13:41:55.072413Z", null));
        statusRepository.save(
                delivered(outgoingInteractive(target2), "2023-10-15T13:41:55.072413Z", null));

        this.webClient
                // when
                .get().uri(
                        "/api/accounts/{accountExternalId}/statistics/messages?from={from}&to={to}",
                        accountExternalId, "2023-10-01", "2023-10-31"
                )
                .header("Authorization", "Bearer " + jwtToken)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody().json("""
                        [
                            {
                                "day": "2023-10-10",
                                "hour": 13,
                                "count": 2
                            },
                            {
                                "day": "2023-10-11",
                                "hour": 11,
                                "count": 1
                            },
                            {
                                "day": "2023-10-11",
                                "hour": 13,
                                "count": 1
                            },
                            {
                                "day": "2023-10-12",
                                "hour": 13,
                                "count": 2
                            },
                            {
                                "day": "2023-10-13",
                                "hour": 11,
                                "count": 1
                            },
                            {
                                "day": "2023-10-13",
                                "hour": 13,
                                "count":3
                            },
                            {
                                "day": "2023-10-14",
                                "hour": 11,
                                "count": 1
                            },
                            {
                                "day": "2023-10-14",
                                "hour": 13,
                                "count": 2
                            },
                            {
                                "day": "2023-10-15",
                                "hour": 11,
                                "count": 1
                            },
                            {
                                "day": "2023-10-15",
                                "hour": 13,
                                "count":4
                            },
                            {
                                "day": "2023-10-16",
                                "hour": 11,
                                "count": 1
                            },
                            {
                                "day": "2023-10-16",
                                "hour": 13,
                                "count": 2
                            },
                            {
                                "day": "2023-10-17",
                                "hour": 11,
                                "count": 1
                            },
                            {
                                "day": "2023-10-17",
                                "hour": 13,
                                "count": 2
                            }
                        ]
                        """, true);
    }

    private MetaTarget targetWithPhoneNumber(MetaPhoneNumber phoneNumber, String destination, int countryCode) {
        return targetRepository.save(new MetaTarget()
                .externalId(randomUUID())
                .phoneNumber(phoneNumber)
                .metaDestination(
                        new MetaDestination()
                                .destination(destination)
                                .countryCode(countryCode)
                ));
    }

    @Test
    void shouldCountMessagesByMonth() {
        // given
        var tenant = tenantRepository.save(
                new MetaTenant()
                        .setExternalId(UUID.fromString("123e4567-e89b-12d3-a456-426614174666"))
        );
        var account = accountRepository.save(
                new MetaAccount()
                        .isDisabled(false)
                        .tenant(tenant)
                        .appId("appId")
                        .filteringMode(DestinationFilteringMode.DEFAULT)
                        .channel(WHATSAPP)
                        .businessAccountId("ba.id2")
                        .accessToken("TheAcCeSsToKen")
                        .externalId(UUID.randomUUID())
                        .metaAppId("123321")
                        .webhookVerifyToken("the_token")
                        .createdAt(Instant.now().minusSeconds(10000000L))
        );

        String jwtToken = BackendTokenGenerator
                .createUserTokenWithAppId("userName", "appId", "123e4567-e89b-12d3-a456-426614174666");

        var phoneNumber = metaPhoneNumberEntityRepository.save(
                new MetaPhoneNumber()
                        .account(account)
                        .externalId(randomUUID())
                        .source("314259224")
                        .name("fake")
                        .phoneNumber("fake")
        );

        prepareTestData(phoneNumber);


        // when
        webClient
                .get()
                .uri("/api/{tenantId}/statistics/user-monthly-count?year={year}",
                        tenant.getExternalId(),
                        "2023")
                .header("Authorization", "Bearer " + jwtToken)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectBody().json("""
                            {
                                "year":2023,
                                "monthlyCount" :
                                    {
                                        "1":0,
                                        "2":0,
                                        "3":0,
                                        "4":0,
                                        "5":13,
                                        "6":0,
                                        "7":0,
                                        "8":0,
                                        "9":0,
                                        "10":0,
                                        "11":0,
                                        "12":0
                                    }
                            }
                        """, true);
    }

    @Test
    @Disabled
    void shouldCountAdminMessagesByMonth() {
        // given
        var tenant = tenantRepository.save(
                new MetaTenant()
                        .setExternalId(UUID.fromString("123e4567-e89b-12d3-a456-426614174666"))
        );
        var account = accountRepository.save(
                new MetaAccount()
                        .isDisabled(false)
                        .tenant(tenant)
                        .appId("sms-portal")
                        .filteringMode(DestinationFilteringMode.DEFAULT)
                        .channel(WHATSAPP)
                        .businessAccountId("ba.id2")
                        .externalId(UUID.randomUUID())
                        .accessToken("TheAcCeSsToKen")
                        .metaAppId("123321")
                        .webhookVerifyToken("the_token")
                        .createdAt(Instant.now().minusSeconds(10000000L))
        );
        String jwtToken = BackendTokenGenerator.createAdminTokenWithAppId("userName", "appId");

        var phoneNumber = metaPhoneNumberEntityRepository.save(
                new MetaPhoneNumber()
                        .account(account)
                        .externalId(randomUUID())
                        .source("3142592212341")
                        .name("fake")
                        .phoneNumber("fake")

        );

        account.createdAt(Instant.now().minusSeconds(10000000L));
        accountRepository.save(account);

        prepareTestData(phoneNumber);


        // when
        webClient
                .get()
                .uri("/api/statistics/user-monthly-count?appId={appId}&year={year}",
                        "sms-portal",
                        "2023")
                .header("Authorization", "Bearer " + jwtToken)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectBody().json("""
                            {
                                "year":2023,
                                "monthlyCount" :
                                    {
                                        "1":0,
                                        "2":0,
                                        "3":0,
                                        "4":0,
                                        "5":13,
                                        "6":0,
                                        "7":0,
                                        "8":0,
                                        "9":0,
                                        "10":0,
                                        "11":0,
                                        "12":0
                                    }
                            }
                        """, true);
    }


    private MetaTarget targetWithDestination(MetaPhoneNumber phoneNumber, String destination) {
        return targetRepository.save(new MetaTarget()
                .externalId(randomUUID())
                .phoneNumber(phoneNumber)
                .metaDestination(
                        new MetaDestination()
                                .destination(destination)
                ));
    }

    private MetaMessage incomingText(MetaTarget target) {
        return textMessage(target, INCOMING, READ);
    }

    private MetaMessage outgoingText(MetaTarget target, StatusType recentStatus) {
        return textMessage(target, OUTGOING, recentStatus);
    }

    private MetaMessage textMessage(MetaTarget target, MessageDirection direction, StatusType recentStatus) {
        return messageRepository.save(
                new MetaTextMessage()
                        .text("this is a text message")
                        .target(target)
                        .externalId(randomUUID())
                        .direction(direction)
                        .recentStatus(recentStatus)
        );
    }

    private MetaMessage outgoingImage(MetaTarget target, StatusType recentStatus) {
        return messageRepository.save(
                new MetaImageMessage()
                        .target(target)
                        .externalId(randomUUID())
                        .direction(OUTGOING)
                        .recentStatus(recentStatus)
        );
    }

    private MetaMessage outgoingVideo(MetaTarget target) {
        return messageRepository.save(
                new MetaVideoMessage()
                        .target(target)
                        .externalId(randomUUID())
                        .direction(OUTGOING)
                        .recentStatus(DELIVERED)
        );
    }

    private MetaMessage outgoingDocument(MetaTarget target) {
        return messageRepository.save(
                new MetaDocumentMessage()
                        .target(target)
                        .externalId(randomUUID())
                        .direction(OUTGOING)
                        .recentStatus(DELIVERED)
        );
    }

    private MetaMessage outgoingLocation(MetaTarget target) {
        return messageRepository.save(
                new MetaLocationMessage()
                        .target(target)
                        .externalId(randomUUID())
                        .direction(OUTGOING)
                        .recentStatus(READ)
        );
    }

    private MetaMessage outgoingInteractive(MetaTarget target) {
        return interactiveMessage(target);
    }

    private MetaMessage interactiveMessage(MetaTarget target) {
        return messageRepository.save(
                new MetaInteractiveMessage()
                        .target(target)
                        .externalId(randomUUID())
                        .direction(OUTGOING)
                        .recentStatus(READ)
        );
    }

    private static MetaMessageStatus sent(
            MetaMessage message, String timestamp, WhatsAppMessageConversation conversation
    ) {
        return messageStatus(message, SENT, timestamp, conversation);
    }

    private static MetaMessageStatus delivered(
            MetaMessage message, String timestamp, WhatsAppMessageConversation conversation
    ) {
        return messageStatus(message, DELIVERED, timestamp, conversation);
    }

    private static MetaMessageStatus messageStatus(
            MetaMessage message, StatusType status, String timestamp, WhatsAppMessageConversation conversation
    ) {
        return new MetaMessageStatus()
                .message(message)
                .messageStatus(status)
                .statusTimestamp(parse(timestamp))
                .conversation(conversation);
    }

    private static WhatsAppMessageConversation utility(String id) {
        return conversation(UTILITY, id);
    }

    private static WhatsAppMessageConversation service(String id) {
        return conversation(SERVICE, id);
    }

    private static WhatsAppMessageConversation conversation(ConversationCategory category, String id) {
        return new WhatsAppMessageConversation()
                .id(id)
                .category(category)
                .expirationTimestamp(Instant.now());
    }

    private void prepareTestData(MetaPhoneNumber phoneNumber) {
        //3 transactional   48 - 3*1  =  3
        //4 promotional     31 - 4*20 = 80
        //5 promotional     48 - 5*10 = 50
        //---------------------------- 133

        prepareMessageData(phoneNumber, 48, null, "1",
                LocalDateTime.of(2023, 5, 12, 10, 13, 14).atZone(UTC));
        prepareMessageData(phoneNumber, 48, null, "2",
                LocalDateTime.of(2023, 5, 12, 10, 13, 14).atZone(UTC));
        prepareMessageData(phoneNumber, 48, null, "3",
                LocalDateTime.of(2023, 5, 12, 11, 13, 14).atZone(UTC));
        prepareMessageData(phoneNumber, 31, null, "4",
                LocalDateTime.of(2023, 5, 13, 12, 13, 14).atZone(UTC));
        prepareMessageData(phoneNumber, 48, "123", "5",
                LocalDateTime.of(2023, 5, 13, 12, 13, 14).atZone(UTC));
        prepareMessageData(phoneNumber, 31, null, "6",
                LocalDateTime.of(2023, 5, 13, 10, 13, 14).atZone(UTC));
        prepareMessageData(phoneNumber, 31, null, "7",
                LocalDateTime.of(2023, 5, 13, 11, 13, 14).atZone(UTC));
        prepareMessageData(phoneNumber, 31, null, "8",
                LocalDateTime.of(2023, 5, 13, 11, 13, 14).atZone(UTC));
        prepareMessageData(phoneNumber, 48, "123", "9",
                LocalDateTime.of(2023, 5, 21, 12, 13, 14).atZone(UTC));
        prepareMessageData(phoneNumber, 48, "123", "10",
                LocalDateTime.of(2023, 5, 22, 13, 13, 14).atZone(UTC));
        prepareMessageData(phoneNumber, 48, null, "11",
                LocalDateTime.of(2023, 5, 24, 14, 13, 14).atZone(UTC));
        prepareMessageData(phoneNumber, 48, null, "12",
                LocalDateTime.of(2023, 5, 31, 14, 13, 14).atZone(UTC));
        //666 is not in pricelist -> default price
        prepareMessageData(phoneNumber, 666, null, "13",
                LocalDateTime.of(2023, 5, 20, 14, 13, 14).atZone(UTC));

    }

    private void prepareMessageData(MetaPhoneNumber phoneNumber, Integer countryCode, String sessionId, String clientMessageUniqueId, ZonedDateTime dateTime) {
        var target = targetRepository.save(MetaTarget.builder()
                .externalId(UUID.randomUUID())
                .metaDestination(
                        new MetaDestination()
                                .destination("12364" + clientMessageUniqueId)
                                .countryCode(countryCode)
                )
                .phoneNumber(phoneNumber)
                .build());
        when(dateTimeProvider.getNow()).thenReturn(Optional.of(dateTime));
        MetaMessage thisIsATextMessage = messageRepository.save(
                new MetaTextMessage()
                        .text("this is a text message")
                        .target(target)
                        .externalId(randomUUID())
                        .direction(MessageDirection.OUTGOING)
                        .recentStatus(StatusType.DELIVERED)
        );

        WhatsAppMessageConversation whatsAppMessageConversation = new WhatsAppMessageConversation()
                .id(UUID.randomUUID().toString())
                .category(ConversationCategory.SERVICE)
                .expirationTimestamp(Instant.now());
        var status = new MetaMessageStatus()
                .message(thisIsATextMessage)
                .statusTimestamp(dateTime.toInstant())
                .messageStatus(StatusType.DELIVERED)
                .conversation(whatsAppMessageConversation);

        // when
        statusRepository.save(status);

    }
}
