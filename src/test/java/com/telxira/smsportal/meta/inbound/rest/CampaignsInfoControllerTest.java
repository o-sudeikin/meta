package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.MockedAuditingEntityListenerConfig;
import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.MetaMessageStatus;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTextMessage;
import com.telxira.smsportal.meta.expose.StatusType;
import com.telxira.smsportal.meta.outbound.persistence.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.time.Instant;
import java.util.UUID;

import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static com.telxira.smsportal.meta.core.model.MessageDirection.OUTGOING;
import static com.telxira.smsportal.meta.expose.StatusType.*;
import static java.util.UUID.randomUUID;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@WithMockUser
@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureTestDatabase(replace = NONE)
@Import({
        MockedRabbitMqConfig.class,
        MockedAuditingEntityListenerConfig.class
})
@DirtiesContext
class CampaignsInfoControllerTest {

    private static final Instant INSTANT = Instant.ofEpochMilli(1705066315639L);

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
    void shouldReturnCampaignStatistics() {
        // given
        Long campaignId = 123L;

        var tenant = tenantRepository.save(new MetaTenant().setExternalId(randomUUID()));
        var account = accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(WHATSAPP)
                        .businessAccountId("ba.id")
                        .accessToken("TheAcCeSsToKen")
                        .externalId(UUID.randomUUID())
                        .metaAppId("123321")
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );
        var phoneNumber = metaPhoneNumberEntityRepository.save(
                new MetaPhoneNumber()
                        .account(account)
                        .externalId(randomUUID())
                        .source("3142592323")
                        .phoneNumber("fake")
                        .name("name")
        );
        var target = targetRepository.save(
                new MetaTarget()
                        .phoneNumber(phoneNumber)
                        .externalId(randomUUID())
                        .metaDestination(new MetaDestination().destination("+1 000 000 000"))
        );

        MetaMessage message1 = createMessage(target, campaignId, DELIVERED, "00000000-1111-0000-0000-000000000000", "wamid.1", 1);
        createMessageStatus(message1, NEW, 0);
        createMessageStatus(message1, SENT, 1);
        createMessageStatus(message1, DELIVERED, 2);

        MetaMessage message2 = createMessage(target, campaignId, DELIVERED, "00000000-2222-0000-0000-000000000000", "wamid.2", 2);
        createMessageStatus(message2, NEW, 0);
        createMessageStatus(message2, SENT, 1);
        createMessageStatus(message2, DELIVERED, 2);

        MetaMessage message3 = createMessage(target, campaignId, READ, "00000000-3333-0000-0000-000000000000", "wamid.3", 3);
        createMessageStatus(message3, NEW, 0);
        createMessageStatus(message3, SENT, 1);
        createMessageStatus(message3, DELIVERED, 2);
        createMessageStatus(message3, READ, 3);

        MetaMessage message4 = createMessage(target, campaignId, NEW, "00000000-4444-0000-0000-000000000000", "wamid.4", 4);
        createMessageStatus(message4, NEW, 0);

        MetaMessage message5 = createMessage(target, campaignId, DELIVERED, "00000000-5555-0000-0000-000000000000", "wamid.5", 5);
        createMessageStatus(message5, NEW, 0);
        createMessageStatus(message5, SENT, 1);
        createMessageStatus(message5, DELIVERED, 2);

        MetaMessage message6 = createMessage(target, campaignId, DELIVERED, "00000011-1111-0000-0000-000000000000", "wamid.111", 6);
        createMessageStatus(message6, NEW, 0);
        createMessageStatus(message6, SENT, 1);
        createMessageStatus(message6, DELIVERED, 2);

        MetaMessage message7 = createMessage(target, campaignId, DELIVERED, "00000000-6666-0000-0000-000000000000", "wamid.6", 7);
        createMessageStatus(message7, NEW, 0);
        createMessageStatus(message7, SENT, 1);
        createMessageStatus(message7, DELIVERED, 2);

        MetaMessage message8 = createMessage(target, campaignId, DELIVERED, "00000000-7777-0000-0000-000000000000", "wamid.7", 8);
        createMessageStatus(message8, NEW, 0);
        createMessageStatus(message8, SENT, 1);
        createMessageStatus(message8, DELIVERED, 2);

        MetaMessage message9 = createMessage(target, campaignId, READ, "00000000-8888-0000-0000-000000000000", "wamid.8", 9);
        createMessageStatus(message9, NEW, 0);
        createMessageStatus(message9, SENT, 1);
        createMessageStatus(message9, DELIVERED, 2);
        createMessageStatus(message9, READ, 3);
        createMessageStatus(message9, READ, 3);

        MetaMessage message10 = createMessage(target, campaignId, SENT, "00000000-9999-0000-0000-000000000000", "wamid.9", 10);
        createMessageStatus(message10, NEW, 0);
        createMessageStatus(message10, SENT, 1);

        MetaMessage messageFromDifferentCampaign = createMessage(target, 456L, READ, "00000001-0000-0000-0000-000000000000", "wamid.10", 11);
        createMessageStatus(messageFromDifferentCampaign, NEW, 0);
        createMessageStatus(messageFromDifferentCampaign, SENT, 1);
        createMessageStatus(messageFromDifferentCampaign, DELIVERED, 2);
        createMessageStatus(messageFromDifferentCampaign, READ, 3);

        MetaMessage messageWithoutCampaign = createMessage(target, null, READ, "00000001-1111-0000-0000-000000000000", "wamid11", 12);
        createMessageStatus(messageWithoutCampaign, NEW, 0);
        createMessageStatus(messageWithoutCampaign, SENT, 1);
        createMessageStatus(messageWithoutCampaign, DELIVERED, 2);
        createMessageStatus(messageWithoutCampaign, READ, 3);

        this.webClient
                // when
                .get().uri(uriBuilder -> uriBuilder
                        .path("/api/campaigns/{campaignId}/statistics")
                        .build(123L))
                .exchange()
                // then
                .expectStatus().isOk()
                .expectBody()
                .json("""
                        [
                             {
                                 "count":6,
                                 "lastEvent":"DELIVERED"
                             },
                             {
                                 "count":2,
                                 "lastEvent":"READ"
                             },
                             {
                                 "count":1,
                                 "lastEvent":"NEW"
                             },
                             {
                                 "count":1,
                                 "lastEvent":"SENT"
                             }
                         ]
                        """, true);
    }

    @Test
    void shouldReturnCampaignLogs() {
        // given
        Long campaignId = 123L;

        var tenant = tenantRepository.save(new MetaTenant().setExternalId(randomUUID()));
        var account = accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(WHATSAPP)
                        .businessAccountId("ba.id")
                        .accessToken("TheAcCeSsToKen")
                        .externalId(UUID.randomUUID())
                        .metaAppId("123321")
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );
        var phoneNumber = metaPhoneNumberEntityRepository.save(
                new MetaPhoneNumber()
                        .account(account)
                        .externalId(randomUUID())
                        .source("31425921")
                        .phoneNumber("fake")
                        .name("name")
        );


        var target = targetRepository.save(
                new MetaTarget()
                        .phoneNumber(phoneNumber)
                        .externalId(randomUUID())
                        .metaDestination(new MetaDestination().destination("+1 000 000 000"))
        );

        MetaMessage message1 = createMessage(target, campaignId, DELIVERED, "00000000-1111-0000-0000-000000000000", "wamid.1", 0);
        createMessageStatus(message1, NEW, 0);
        createMessageStatus(message1, SENT, 1);
        createMessageStatus(message1, DELIVERED, 2);

        MetaMessage message2 = createMessage(target, campaignId, DELIVERED, "00000000-2222-0000-0000-000000000000", "wamid.2", 1);
        createMessageStatus(message2, NEW, 0);
        createMessageStatus(message2, SENT, 1);
        createMessageStatus(message2, DELIVERED, 2);

        MetaMessage message3 = createMessage(target, campaignId, READ, "00000000-3333-0000-0000-000000000000", "wamid.3", 2);
        createMessageStatus(message3, NEW, 0);
        createMessageStatus(message3, SENT, 1);
        createMessageStatus(message3, DELIVERED, 2);
        createMessageStatus(message3, READ, 3);

        MetaMessage message4 = createMessage(target, campaignId, NEW, "00000000-4444-0000-0000-000000000000", "wamid.4", 3);
        createMessageStatus(message4, NEW, 0);

        MetaMessage message5 = createMessage(target, campaignId, DELIVERED, "00000000-5555-0000-0000-000000000000", "wamid.5", 4);
        createMessageStatus(message5, NEW, 0);
        createMessageStatus(message5, SENT, 1);
        createMessageStatus(message5, DELIVERED, 2);

        MetaMessage message6 = createMessage(target, campaignId, DELIVERED, "00000011-1111-0000-0000-000000000000", "wamid.111", 5);
        createMessageStatus(message6, NEW, 0);
        createMessageStatus(message6, SENT, 1);
        createMessageStatus(message6, DELIVERED, 2);

        MetaMessage message7 = createMessage(target, campaignId, DELIVERED, "00000000-6666-0000-0000-000000000000", "wamid.6", 6);
        createMessageStatus(message7, NEW, 0);
        createMessageStatus(message7, SENT, 1);
        createMessageStatus(message7, DELIVERED, 2);

        MetaMessage message8 = createMessage(target, campaignId, DELIVERED, "00000000-7777-0000-0000-000000000000", "wamid.7", 7);
        createMessageStatus(message8, NEW, 0);
        createMessageStatus(message8, SENT, 1);
        createMessageStatus(message8, DELIVERED, 2);

        MetaMessage message9 = createMessage(target, campaignId, READ, "00000000-8888-0000-0000-000000000000", "wamid.8", 8);
        createMessageStatus(message9, NEW, 0);
        createMessageStatus(message9, SENT, 1);
        createMessageStatus(message9, DELIVERED, 2);
        createMessageStatus(message9, READ, 3);
        createMessageStatus(message9, READ, 3);

        MetaMessage message10 = createMessage(target, campaignId, SENT, "00000000-9999-0000-0000-000000000000", "wamid.9", 9);
        createMessageStatus(message10, NEW, 0);
        createMessageStatus(message10, SENT, 1);

        MetaMessage messageFromDifferentCampaign = createMessage(target, 456L, READ, "00000001-0000-0000-0000-000000000000", "wamid.10", 10);
        createMessageStatus(messageFromDifferentCampaign, NEW, 0);
        createMessageStatus(messageFromDifferentCampaign, SENT, 1);
        createMessageStatus(messageFromDifferentCampaign, DELIVERED, 2);
        createMessageStatus(messageFromDifferentCampaign, READ, 3);

        MetaMessage messageWithoutCampaign = createMessage(target, null, READ, "00000001-1111-0000-0000-000000000000", "wamid.11", 11);
        createMessageStatus(messageWithoutCampaign, NEW, 0);
        createMessageStatus(messageWithoutCampaign, SENT, 1);
        createMessageStatus(messageWithoutCampaign, DELIVERED, 2);
        createMessageStatus(messageWithoutCampaign, READ, 3);

        this.webClient
                // when
                .get().uri(uriBuilder -> uriBuilder
                        .path("/api/campaigns/{campaignId}/logs")
                        .queryParam("page", 0)
                        .queryParam("size", 20)
                        .build(123L))
                .exchange()
                // then
                .expectStatus().isOk()
                .expectBody()
                .json("""
                        {
                            "content":[
                                {
                                    "id":"00000000-9999-0000-0000-000000000000",
                                    "phoneNumber":"+1 000 000 000",
                                    "metaMessageId":"wamid.9",
                                    "direction":"outgoing",
                                    "type":"text",
                                    "message":{
                                        "text":"message"
                                    },
                                    "status":"SENT",
                                    "createdAt":"2023-10-12T11:42:04.072413Z",
                                    "createdAtTimestamp": 1697110924072
                                },
                                {
                                    "id":"00000000-8888-0000-0000-000000000000",
                                    "phoneNumber":"+1 000 000 000",
                                    "metaMessageId":"wamid.8",
                                    "direction":"outgoing",
                                    "type":"text",
                                    "message":{
                                        "text":"message"
                                    },
                                    "status":"READ",
                                    "createdAt":"2023-10-12T11:42:03.072413Z",
                                    "createdAtTimestamp": 1697110923072
                                },
                                {
                                    "id":"00000000-7777-0000-0000-000000000000",
                                    "phoneNumber":"+1 000 000 000",
                                    "metaMessageId":"wamid.7",
                                    "direction":"outgoing",
                                    "type":"text",
                                    "message":{
                                        "text":"message"
                                    },
                                    "status":"DELIVERED",
                                    "createdAt":"2023-10-12T11:42:02.072413Z",
                                    "createdAtTimestamp": 1697110922072
                                },
                                {
                                    "id":"00000000-6666-0000-0000-000000000000",
                                    "phoneNumber":"+1 000 000 000",
                                    "metaMessageId":"wamid.6",
                                    "direction":"outgoing",
                                    "type":"text",
                                    "message":{
                                        "text":"message"
                                    },
                                    "status":"DELIVERED",
                                    "createdAt":"2023-10-12T11:42:01.072413Z",
                                    "createdAtTimestamp": 1697110921072
                                },
                                {
                                    "id":"00000011-1111-0000-0000-000000000000",
                                    "phoneNumber":"+1 000 000 000",
                                    "metaMessageId":"wamid.111",
                                    "direction":"outgoing",
                                    "type":"text",
                                    "message":{
                                        "text":"message"
                                    },
                                    "status":"DELIVERED",
                                    "createdAt":"2023-10-12T11:42:00.072413Z",
                                    "createdAtTimestamp": 1697110920072
                                },
                                {
                                    "id":"00000000-5555-0000-0000-000000000000",
                                    "phoneNumber":"+1 000 000 000",
                                    "metaMessageId":"wamid.5",
                                    "direction":"outgoing",
                                    "type":"text",
                                    "message":{
                                        "text":"message"
                                    },
                                    "status":"DELIVERED",
                                    "createdAt":"2023-10-12T11:41:59.072413Z",
                                    "createdAtTimestamp": 1697110919072
                                },
                                {
                                    "id":"00000000-4444-0000-0000-000000000000",
                                    "phoneNumber":"+1 000 000 000",
                                    "metaMessageId":"wamid.4",
                                    "direction":"outgoing",
                                    "type":"text",
                                    "message":{
                                        "text":"message"
                                    },
                                    "status":"NEW",
                                    "createdAt":"2023-10-12T11:41:58.072413Z",
                                    "createdAtTimestamp": 1697110918072
                                },
                                {
                                    "id":"00000000-3333-0000-0000-000000000000",
                                    "phoneNumber":"+1 000 000 000",
                                    "metaMessageId":"wamid.3",
                                    "direction":"outgoing",
                                    "type":"text",
                                    "message":{
                                        "text":"message"
                                    },
                                    "status":"READ",
                                    "createdAt":"2023-10-12T11:41:57.072413Z",
                                    "createdAtTimestamp": 1697110917072
                                },
                                {
                                    "id":"00000000-2222-0000-0000-000000000000",
                                    "phoneNumber":"+1 000 000 000",
                                    "metaMessageId":"wamid.2",
                                    "direction":"outgoing",
                                    "type":"text",
                                    "message":{
                                        "text":"message"
                                    },
                                    "status":"DELIVERED",
                                    "createdAt":"2023-10-12T11:41:56.072413Z",
                                    "createdAtTimestamp": 1697110916072
                                },
                                {
                                    "id":"00000000-1111-0000-0000-000000000000",
                                    "phoneNumber":"+1 000 000 000",
                                    "metaMessageId":"wamid.1",
                                    "direction":"outgoing",
                                    "type":"text",
                                    "message":{
                                        "text":"message"
                                    },
                                    "status":"DELIVERED",
                                    "createdAt":"2023-10-12T11:41:55.072413Z",
                                    "createdAtTimestamp": 1697110915072
                                }
                            ],
                            "pageable":{
                                "pageNumber":0,
                                "pageSize":20,
                                "sort":{
                                    "empty":false,
                                    "sorted":true,
                                    "unsorted":false
                                },
                                "offset":0,
                                "unpaged":false,
                                "paged":true
                            },
                            "last":true,
                            "size":20,
                            "number":0,
                            "sort":{
                                "empty":false,
                                "sorted":true,
                                "unsorted":false
                            },
                            "first":true,
                            "numberOfElements":10,
                            "empty":false
                        }
                        """, true);
    }

    public MetaMessage createMessage(MetaTarget target, Long campaignId, StatusType messageStatus, String externalId, String metaMessageId, long secondsToAdd) {
        return messageRepository.save(
                new MetaTextMessage("message")
                        .externalId(UUID.fromString(externalId))
                        .target(target)
                        .direction(OUTGOING)
                        .metaMessageId(metaMessageId)
                        .campaignId(campaignId)
                        .recentStatus(messageStatus)
                        .createdAt(Instant.parse("2023-10-12T11:41:55.072413Z").plusSeconds(secondsToAdd))
        );
    }

    private void createMessageStatus(MetaMessage message, StatusType messageStatus, int millisToAdd) {
        statusRepository.save(
                new MetaMessageStatus()
                        .message(message)
                        .messageStatus(messageStatus)
                        .details("example details")
                        .statusTimestamp(INSTANT.plusMillis(millisToAdd))
        );
    }

}
