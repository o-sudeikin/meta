package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.MinIoTestContainer;
import com.telxira.smsportal.meta.RabbitMqTestContainer;
import com.telxira.smsportal.meta.TestAsyncConfig;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.MetaTarget;
import com.telxira.smsportal.meta.core.model.MetaTenant;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.outbound.persistence.*;
import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.MessageCategoryDefaultPrice;
import com.telxira.smsportal.pricing.core.model.Pricing;
import com.telxira.smsportal.pricing.core.model.PricingSchedule;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import io.cloudevents.CloudEvent;
import io.cloudevents.core.builder.CloudEventBuilder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.MinIOContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static com.telxira.smsportal.meta.expose.StatusType.NEW;
import static java.util.UUID.randomUUID;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.greaterThan;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@Testcontainers
@AutoConfigureWireMock(port = 0)
@TestPropertySource(properties = {
        "whatsapp.api.url=http://localhost:${wiremock.server.port}",
        "server.public.media.base.endpoint=https://example.com/media"
})
@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureTestDatabase(replace = NONE)
@Import(TestAsyncConfig.class)
class MetaTargetUpdateTest {

    @Container
    private static final RabbitMQContainer rabbitMq = RabbitMqTestContainer.createRabbitMq();

    @Container
    private static final MinIOContainer minIo = MinIoTestContainer.createMinIo();

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        RabbitMqTestContainer.registerProperties(registry, rabbitMq);
        MinIoTestContainer.registerProperties(registry, minIo);
    }

    @Autowired
    private WebTestClient webClient;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private MetaTenantEntityRepository tenantRepository;

    @Autowired
    private MetaAccountEntityRepository accountRepository;

    @Autowired
    private MetaTargetEntityRepository targetRepository;

    @Autowired
    private MetaMessageEntityRepository messageRepository;

    @Autowired
    private MetaPhoneNumberEntityRepository phoneNumberRepository;

    @Autowired
    private PricingRepository pricingRepository;

    @Value("${whatsapp.rabbitmq.exchange.name}")
    private String exchangeName;

    @Value("${whatsapp.rabbitmq.queues.send-message.routing-key}")
    private String sendMessageRoutingKey;

    @BeforeEach
    void setUp() {
        messageRepository.deleteAll();
        targetRepository.deleteAll();
        accountRepository.deleteAll();
        tenantRepository.deleteAll();
        pricingRepository.save(
                Pricing.builder()
                        .schedule(new PricingSchedule(LocalDate.now().minusDays(1L), LocalDate.now().plusDays(1L)))
                        .country(new Country(1))
                        .businessAccountId("ba.id")
                        .price(
                                new MessageCategoryDefaultPrice(
                                        new BigDecimal("0.1"),
                                        new BigDecimal("0.2"),
                                        new BigDecimal("0.3"),
                                        new BigDecimal("0.4"),
                                        new BigDecimal("0.5")))
                        .build());
    }

    @AfterEach
    void tearDown() {
        messageRepository.deleteAll();
        targetRepository.deleteAll();
        accountRepository.deleteAll();
        tenantRepository.deleteAll();
    }

    @Test
    public void shouldUpdateTheTargetLastActivityWhenNewMessageIsSend() {
        // given
        var tenant = tenantRepository.save(new MetaTenant().setExternalId(randomUUID()));
        MetaAccount account = new MetaAccount()
                .tenant(tenant)
                .channel(WHATSAPP)
                .businessAccountId("ba.id")
                .accessToken("TheAcCeSsToKen")
                .metaAppId("123321")
                .externalId(UUID.randomUUID())
                .webhookVerifyToken("the_token")
                .appId("appId");
        accountRepository.save(account);
        phoneNumberRepository.save(
                new MetaPhoneNumber()
                        .account(account)
                        .externalId(UUID.fromString("00000001-0001-0001-0001-000000000001"))
                        .source("3142592")
                        .phoneNumber("fake")
                        .name("name"));
        List<MetaTarget> baseTargets = getBaseTargets();
        // expect: target last activity and target last message received date is null
        assertThat(baseTargets, is(empty()));

        // given
        var firstMessage = cloudEventWithTextMessage("1");
        var secondMessage = cloudEventWithTextMessage("2");
        stubFor(
                post(urlPathEqualTo("/3142592/messages"))
                        .withHeader("Authorization", equalTo("Bearer TheAcCeSsToKen"))
                        .withRequestBody(equalToJson("""
                                {
                                  "messaging_product": "whatsapp",
                                  "to": "+19512623062",
                                  "type": "text",
                                  "text": {
                                    "body" : "this is a test message 1"
                                  }
                                }
                                """
                        ))
                        .willReturn(okJson("""
                                {
                                    "messaging_product": "whatsapp",
                                    "contacts": [
                                        {
                                            "input": "19512623062",
                                            "wa_id": "19512623062"
                                        }
                                    ],
                                    "messages": [
                                        {
                                            "id": "wamid.666"
                                        }
                                    ]
                                }
                                """
                        ))
        );

        stubFor(
                post(urlPathEqualTo("/3142592/messages"))
                        .withHeader("Authorization", equalTo("Bearer TheAcCeSsToKen"))
                        .withRequestBody(equalToJson("""
                                {
                                  "messaging_product": "whatsapp",
                                  "to": "+19512623062",
                                  "type": "text",
                                  "text": {
                                    "body" : "this is a test message 2"
                                  }
                                }
                                """
                        ))
                        .willReturn(okJson("""
                                {
                                    "messaging_product": "whatsapp",
                                    "contacts": [
                                        {
                                            "input": "19512623062",
                                            "wa_id": "19512623062"
                                        }
                                    ],
                                    "messages": [
                                        {
                                            "id": "wamid.667"
                                        }
                                    ]
                                }
                                """
                        ))
        );

        // when
        rabbitTemplate.convertAndSend(exchangeName, sendMessageRoutingKey, firstMessage);

        // then
        await()
                .atMost(10, SECONDS)
                .until(() -> !messageRepository.findAll().isEmpty());

        var foundMessages = messageRepository.findAll();
        var firstSavedMessage = foundMessages.get(0);

        await()
                .atMost(10, SECONDS)
                .until(() -> getMessageById(firstSavedMessage.id()).recentStatus() == NEW);

        // expect: there's only one target
        List<MetaTarget> allTargets = targetRepository.findAll();
        assertEquals(1, allTargets.size());

        var target = allTargets.get(0);

        // expect: target change only last activity and there's target last message received date is null
        assertNotNull(target.lastActivity());
        assertNull(target.lastMessageReceivedDate());

        //when
        rabbitTemplate.convertAndSend(exchangeName, sendMessageRoutingKey, secondMessage);

        // then
        await()
                .atMost(10, SECONDS)
                .until(() -> messageRepository.findAll().size() > 1);

        foundMessages = messageRepository.findAll();

        var secondSavedMessage = foundMessages.stream().filter(message -> !Objects.equals(message.id(), firstSavedMessage.id())).toList().get(0);

        await()
                .atMost(10, SECONDS)
                .until(() -> getMessageById(firstSavedMessage.id()).recentStatus() == NEW
                        && getMessageById(secondSavedMessage.id()).recentStatus() == NEW);

        // expect: there's still only one target
        List<MetaTarget> allTargetsAfterSecondMessage = targetRepository.findAll();
        assertEquals(1, allTargets.size());

        var updatedTarget = allTargetsAfterSecondMessage.get(0);

        // expect: target update only last activity and there's target last message received date is null
        assertNotNull(updatedTarget.lastActivity());
        assertNull(updatedTarget.lastMessageReceivedDate());
        assertNotEquals(updatedTarget.lastActivity(), target.lastActivity());
        assertThat(updatedTarget.lastActivity(), greaterThan(target.lastActivity()));
    }

    @Disabled
    @Test
    public void shouldUpdateTargetsLastMessageReceivedWhenNewMessageIsReceived() {
        var tenant = tenantRepository.save(new MetaTenant().setExternalId(randomUUID()));
        MetaAccount account = new MetaAccount()
                .tenant(tenant)
                .channel(WHATSAPP)
                .businessAccountId("ba.id")
                .accessToken("TheAcCeSsToKen")
                .metaAppId("123321")
                .webhookVerifyToken("the_token")
                .appId("appId");
        accountRepository.save(account);
        phoneNumberRepository.save(
                new MetaPhoneNumber()
                        .account(account)
                        .externalId(UUID.fromString("04da0958-92b9-402c-a72e-cf5c52accfbe"))
                        .source("3142593"));
        this.webClient
                .post()
                .uri("/api/whatsapp/webhooks/04da0958-92b9-402c-a72e-cf5c52accfbe")
                .contentType(APPLICATION_JSON)
                .bodyValue("""
                        {
                          "object": "whatsapp_business_account",
                          "entry": [{
                            "id": "ba.id",
                            "changes": [{
                              "value": {
                                "messaging_product": "whatsapp",
                                "metadata": {
                                  "display_phone_number": "PHONE-NUMBER",
                                  "phone_number_id": "3142593"
                                },
                                "messages": [{
                                  "id": "msg.id",
                                  "from": "48333333333",
                                  "type": "text",
                                  "text": {
                                    "body": "the message body"
                                  }
                                }]
                              },
                              "field": "messages"
                            }]
                          }]
                        }
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody().isEmpty();

        var savedMessage = messageRepository.findByMetaMessageId("msg.id");
        var target = savedMessage.get().target();

        assertNotNull(target.lastActivity());
        assertNotNull(target.lastMessageReceivedDate());
    }

    private List<MetaTarget> getBaseTargets() {
        return targetRepository.findAll();
    }

    private MetaMessage getMessageById(Long id) {
        return messageRepository.findById(id).get();
    }

    private static CloudEvent cloudEventWithTextMessage(String messageSuffix) {
        return CloudEventBuilder.v1()
                .withId("event.id.123")
                .withSource(URI.create("send-message-test"))
                .withType("text")
                .withDataContentType(APPLICATION_JSON_VALUE)
                .withData(String.format("""
                        {
                          "channel": "WHATSAPP",
                          "accountId": "00000001-0001-0001-0001-000000000001",
                                                "phoneNumberExternalId": "03da0958-92b9-402c-a72e-cf5c52accfbe",
                          "clientMessageUniqueId": "%s",
                          "destination": "19512623062",
                          "message": {
                            "type": "text",
                            "text": "this is a test message %s"
                          }
                        }
                        """, randomUUID(), messageSuffix).getBytes())
                .build();
    }
}
