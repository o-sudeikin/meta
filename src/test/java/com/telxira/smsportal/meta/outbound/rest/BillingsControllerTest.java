package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.meta.MockedAuditingEntityListenerConfig;
import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.MetaMessageStatus;
import com.telxira.smsportal.meta.core.model.message.WhatsAppMessageConversation;
import com.telxira.smsportal.meta.core.model.message.typed.MetaImageMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTextMessage;
import com.telxira.smsportal.meta.expose.ConversationCategory;
import com.telxira.smsportal.meta.expose.StatusType;
import com.telxira.smsportal.meta.outbound.persistence.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.time.Instant;
import java.util.UUID;

import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static com.telxira.smsportal.meta.core.model.MessageDirection.INCOMING;
import static com.telxira.smsportal.meta.core.model.MessageDirection.OUTGOING;
import static com.telxira.smsportal.meta.expose.ConversationCategory.SERVICE;
import static com.telxira.smsportal.meta.expose.ConversationCategory.UTILITY;
import static com.telxira.smsportal.meta.expose.StatusType.*;
import static java.time.Instant.parse;
import static java.util.UUID.randomUUID;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@WithMockUser
@SpringBootTest
@AutoConfigureWebTestClient
@AutoConfigureTestDatabase(replace = NONE)
@Import({
        MockedRabbitMqConfig.class,
        MockedAuditingEntityListenerConfig.class
})
@DirtiesContext
class BillingsControllerTest {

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
        var tenant = tenantRepository.save(
                new MetaTenant()
                        .setExternalId(externalId)
        );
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
                        .externalId(UUID.randomUUID())
                        .source("3142592" + randomUUID().toString().substring(0, 3))
                        .phoneNumber("fake")
                        .name("name")
        );

        var target1 = target(phoneNumber, 48, "+48111222333");
        var target2 = target(phoneNumber, 48, "+48222333444");
        var target3 = target(phoneNumber, 44, "+44333444555");

        // info: message with duplicated status will not be counted twice
        var duplicatedStatusIsHandledProperly =
                delivered(outgoingText(target1), "2023-10-31T11:41:55.072413Z", service("target-1-conv-1"));
        statusRepository.save(duplicatedStatusIsHandledProperly);
        statusRepository.save(duplicatedStatusIsHandledProperly);

        // info: will be counted normally
        statusRepository.save(
                delivered(outgoingText(target1), "2023-10-01T13:41:55.072413Z", service("target-1-conv-2")));

        // info: message without delivered status will not be counted
        statusRepository.save(
                sent(outgoingImage(target1, SENT), "2023-10-02T13:41:55.072413Z", service("target-1-conv-3")));

        // info: conversation started earlier will not be counted
        statusRepository.save(
                delivered(outgoingText(target2), "2023-09-30T11:41:55.072413Z", service("target-2-conv-1")));
        statusRepository.save(
                delivered(outgoingImage(target2, READ), "2023-10-01T11:41:55.072413Z", service("target-2-conv-1")));

        // info: incoming message will not be counted
        statusRepository.save(
                delivered(incomingText(target2), "2023-10-01T11:41:55.072413Z", service("target-2-conv-2")));

        // info: will be counted normally
        statusRepository.save(
                delivered(outgoingText(target3), "2023-10-01T11:41:55.072413Z", service("target-3-conv-1")));
        statusRepository.save(
                delivered(outgoingText(target3), "2023-10-03T11:41:55.072413Z", service("target-3-conv-2")));
        statusRepository.save(
                delivered(outgoingImage(target3, READ), "2023-10-05T11:41:55.072413Z", service("target-3-conv-3")));
        statusRepository.save(
                delivered(outgoingText(target3), "2023-10-07T11:41:55.072413Z", utility("target-3-conv-4")));

        this.webClient
                // when
                .get().uri(
                        "/api/accounts/{businessAccountId}/billings/conversations?from={from}&to={to}",
                        account.businessAccountId(), "2023-10-01", "2023-10-31"
                ).exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody().json("""
                        [
                            {
                                "countryCode": 44,
                                "category": "service",
                                "count": 3
                            },
                            {
                                "countryCode": 44,
                                "category": "utility",
                                "count": 1
                            },
                            {
                                "countryCode": 48,
                                "category": "service",
                                "count": 2
                            }
                        ]
                        """, true);
    }

    @Test
    void shouldCountMessagesBetweenDatesForWhatsApp() {
        // given
        UUID externalId = randomUUID();
        var tenant = tenantRepository.save(
                new MetaTenant()
                        .setExternalId(externalId)
        );
        var account = accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(WHATSAPP)
                        .businessAccountId("ba.id")
                        .accessToken("TheAcCeSsToKen")
                        .metaAppId("123321")
                        .webhookVerifyToken("the_token")
                        .externalId(UUID.randomUUID())
                        .metaAppId("123321")
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );
        var phoneNumber = metaPhoneNumberEntityRepository.save(
                new MetaPhoneNumber()
                        .account(account)
                        .externalId(UUID.randomUUID())
                        .source("3142592" + randomUUID().toString().substring(0, 3))
                        .name("fake")
                        .phoneNumber("fake")
        );

        var target1 = target(phoneNumber, 48, "+48111222333");
        var target2 = target(phoneNumber, 48, "+48222333444");
        var target3 = target(phoneNumber, 44, "+44333444555");

        // info: message with duplicated status will not be counted twice
        var duplicatedStatusIsHandledProperly =
                delivered(outgoingText(target1), "2023-10-31T11:41:55.072413Z", service("target-1-conv-1"));
        statusRepository.save(duplicatedStatusIsHandledProperly);
        statusRepository.save(duplicatedStatusIsHandledProperly);

        // info: will be counted normally
        statusRepository.save(
                delivered(outgoingText(target1), "2023-10-01T13:41:55.072413Z", service("target-1-conv-2")));

        // info: message without delivered status will not be counted
        statusRepository.save(
                sent(outgoingImage(target1, SENT), "2023-10-02T13:41:55.072413Z", service("target-1-conv-3")));

        // info: conversation started earlier will not be counted
        statusRepository.save(
                delivered(outgoingText(target2), "2023-09-30T11:41:55.072413Z", service("target-2-conv-1")));
        statusRepository.save(
                delivered(outgoingImage(target2, READ), "2023-10-01T11:41:55.072413Z", service("target-2-conv-1")));

        // info: incoming message will not be counted
        statusRepository.save(
                delivered(incomingText(target2), "2023-10-01T11:41:55.072413Z", service("target-2-conv-2")));

        // info: will be counted normally
        statusRepository.save(
                delivered(outgoingText(target3), "2023-10-01T11:41:55.072413Z", service("target-3-conv-1")));
        statusRepository.save(
                delivered(outgoingText(target3), "2023-10-03T11:41:55.072413Z", service("target-3-conv-2")));
        statusRepository.save(
                delivered(outgoingImage(target3, READ), "2023-10-05T11:41:55.072413Z", service("target-3-conv-3")));
        statusRepository.save(
                delivered(outgoingText(target3), "2023-10-07T11:41:55.072413Z", utility("target-3-conv-4")));

        this.webClient
                // when
                .get().uri(
                        "/api/accounts/{businessAccountId}/billings/messages?from={from}&to={to}",
                        account.businessAccountId(), "2023-10-01", "2023-10-31"
                ).exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody().json("""
                        [
                            {
                               "countryCode": 44,
                               "category": "service",
                               "count": 3
                            },
                            {
                               "countryCode": 48,
                               "category": "service",
                               "count": 3
                            },
                            {
                               "countryCode": 44,
                               "category": "utility",
                               "count": 1
                            }
                         ]
                        """, true);
    }

    @ParameterizedTest
    @EnumSource(value = ChannelType.class, names = {"MESSENGER", "INSTAGRAM"})
    void shouldCountMessagesBetweenDatesForMessengerAndInstagram(ChannelType channel) {
        // given
        UUID externalId = randomUUID();
        var tenant = tenantRepository.save(
                new MetaTenant()
                        .setExternalId(externalId)
        );
        var account = accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(channel)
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
                        .externalId(UUID.randomUUID())
                        .source("3142592" + randomUUID().toString().substring(0, 3))
                        .name("fake")
                        .phoneNumber("fake")
        );

        var target1 = targetWithoutCountryCode(phoneNumber, "+48111222333");
        var target2 = targetWithoutCountryCode(phoneNumber, "+48222333444");
        var target3 = targetWithoutCountryCode(phoneNumber, "+44333444555");

        // info: message with duplicated status will not be counted twice
        var duplicatedStatusIsHandledProperly =
                delivered(outgoingText(target1), "2023-10-31T11:41:55.072413Z", null);
        statusRepository.save(duplicatedStatusIsHandledProperly);
        statusRepository.save(duplicatedStatusIsHandledProperly);

        // info: will be counted normally
        statusRepository.save(
                delivered(outgoingText(target1), "2023-10-01T13:41:55.072413Z", null));

        // info: message without delivered status will not be counted
        statusRepository.save(
                sent(outgoingImage(target1, SENT), "2023-10-02T13:41:55.072413Z", null));

        // info: conversation started earlier will not be counted
        statusRepository.save(
                delivered(outgoingText(target2), "2023-09-30T11:41:55.072413Z", null));
        statusRepository.save(
                delivered(outgoingImage(target2, READ), "2023-10-01T11:41:55.072413Z", null));

        // info: incoming message will not be counted
        statusRepository.save(
                delivered(incomingText(target2), "2023-10-01T11:41:55.072413Z", null));

        // info: will be counted normally
        statusRepository.save(
                delivered(outgoingText(target3), "2023-10-01T11:41:55.072413Z", null));
        statusRepository.save(
                delivered(outgoingText(target3), "2023-10-03T11:41:55.072413Z", null));
        statusRepository.save(
                delivered(outgoingImage(target3, READ), "2023-10-05T11:41:55.072413Z", null));
        statusRepository.save(
                delivered(outgoingText(target3), "2023-10-07T11:41:55.072413Z", null));

        this.webClient
                // when
                .get().uri(
                        "/api/accounts/{businessAccountId}/billings/messages?from={from}&to={to}",
                        account.businessAccountId(), "2023-10-01", "2023-10-31"
                ).exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody().json("""
                        [
                             {
                                 "count": 7
                             }
                         ]
                        """, true);
    }

    private MetaTarget target(MetaPhoneNumber phoneNumber, int countryCode, String destination) {
        return targetRepository.save(new MetaTarget()
                .externalId(randomUUID())
                .phoneNumber(phoneNumber)
                .metaDestination(
                        new MetaDestination()
                                .destination(destination)
                                .countryCode(countryCode)
                ));
    }

    private MetaTarget targetWithoutCountryCode(MetaPhoneNumber phoneNumber, String destination) {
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

    private MetaMessage outgoingText(MetaTarget target) {
        return textMessage(target, OUTGOING, READ);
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
        return imageMessage(target, recentStatus);
    }

    private MetaMessage imageMessage(MetaTarget target, StatusType recentStatus) {
        return messageRepository.save(
                new MetaImageMessage()
                        .target(target)
                        .externalId(randomUUID())
                        .direction(MessageDirection.OUTGOING)
                        .recentStatus(recentStatus)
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
}
