package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.MinIoTestContainer;
import com.telxira.smsportal.meta.RabbitMqTestContainer;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.MetaTenant;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTextMessage;
import com.telxira.smsportal.meta.outbound.persistence.*;
import com.telxira.smsportal.pricing.core.model.*;
import com.telxira.smsportal.pricing.core.port.outbound.BannedCountryRepository;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import io.cloudevents.core.builder.CloudEventBuilder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.MinIOContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.UUID;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static com.telxira.smsportal.meta.expose.StatusType.NEW;
import static java.util.UUID.randomUUID;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@Testcontainers
@AutoConfigureWireMock(port = 0)
@TestPropertySource(properties = {
        "whatsapp.api.url=http://localhost:${wiremock.server.port}",
        "server.public.media.base.endpoint=https://example.com/media"
})
@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureTestDatabase(replace = NONE)
class MetaSendMessageUseCaseTest {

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
    private MetaTenantEntityRepository tenantRepository;

    @Autowired
    private MetaAccountEntityRepository accountRepository;

    @Autowired
    private MetaPhoneNumberEntityRepository phoneNumberRepository;

    @Autowired
    private MetaTargetEntityRepository targetRepository;

    @Autowired
    private MetaMessageEntityRepository messageRepository;

    @Autowired
    private MetaMessageStatusEntityRepository statusRepository;

    @Autowired
    private BannedCountryRepository bannedCountryRepository;

    @Autowired
    private PricingRepository pricingRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Value("${whatsapp.rabbitmq.exchange.name}")
    private String exchangeName;

    @Value("${whatsapp.rabbitmq.queues.send-message.routing-key}")
    private String sendMessageRoutingKey;

    @BeforeEach
    void setUp() {
        var tenant = tenantRepository.save(
                new MetaTenant()
                        .setExternalId(randomUUID())
        );

        var account = accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(WHATSAPP)
                        .businessAccountId("ba.id99")
                        .accessToken("TheAcCeSsToKen")
                        .externalId(randomUUID())
                        .metaAppId("123321")
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );

        phoneNumberRepository.save(
                new MetaPhoneNumber()
                        .account(account)
                        .source("3142592857")
                        .externalId(UUID.fromString("20000001-0001-0001-0001-000000000001"))
                        .phoneNumber("fake")
                        .name("fake")
        );

        pricingRepository.save(
                Pricing.builder()
                        .schedule(new PricingSchedule(LocalDate.now().minusDays(1L), LocalDate.now().plusDays(1L)))
                        .country(new Country(1))
                        .businessAccountId("ba.id99")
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
        statusRepository.deleteAll();
        targetRepository.deleteAll();
        accountRepository.deleteAll();
        tenantRepository.deleteAll();
    }


    @Test
    public void shouldSendTextMessageToWhatsApp() {
        // given
        var message = CloudEventBuilder.v1()
                .withId("event.id.123")
                .withSource(URI.create("send-message-test"))
                .withType("text")
                .withDataContentType(APPLICATION_JSON_VALUE)
                .withData("""
                        {
                          "channel": "WHATSAPP",
                          "accountId": "20000001-0001-0001-0001-000000000001",
                          "clientMessageUniqueId": "00000011-0011-0011-0011-000000000011",
                          "destination": "19512623062",
                          "message": {
                            "type": "text",
                            "text": "this is a test message"
                          }
                        }
                        """.getBytes())
                .build();
        stubFor(
                post(urlPathEqualTo("/3142592857/messages"))
                        .withHeader("Authorization", equalTo("Bearer TheAcCeSsToKen"))
                        .withRequestBody(equalToJson("""
                                {
                                  "messaging_product": "whatsapp",
                                  "to": "+19512623062",
                                  "type": "text",
                                  "text": {
                                    "body" : "this is a test message"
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

        // when
        rabbitTemplate.convertAndSend(exchangeName, sendMessageRoutingKey, message);

        // then
        await()
                .atMost(1, SECONDS)
                .until(() -> !messageRepository.findAll().isEmpty());

        var foundMessages = messageRepository.findAll();

        assertEquals(1, foundMessages.size());

        var savedMessage = foundMessages.get(0);

        // expect: sent message is saved
        assertInstanceOf(MetaTextMessage.class, savedMessage);
        assertEquals("this is a test message", ((MetaTextMessage) savedMessage).text());

        await()
                .atMost(5, SECONDS)
                .until(() -> getMessageById(savedMessage.id()).recentStatus() == NEW);

        var foundStatus = statusRepository.findAll();

        assertEquals(0, foundStatus.size());

        var updatedMessage = getMessageById(savedMessage.id());

        // expect: received metaMessageId and new status are saved
        assertEquals(savedMessage.id(), updatedMessage.id());
        assertEquals("wamid.666", updatedMessage.metaMessageId());
        assertEquals(NEW, updatedMessage.recentStatus());
    }

    @Test
    @Transactional
    void shouldFailToSendWhatsappMessageToBannedCountry() {
        // given
        bannedCountryRepository.save(
                BannedCountry.builder()
                        .country(new Country(1))
                        .businessAccountId("ba.id99")
                        .build());

        // and
        var message = CloudEventBuilder.v1()
                .withId("event.id.123")
                .withSource(URI.create("send-message-test"))
                .withType("text")
                .withDataContentType(APPLICATION_JSON_VALUE)
                .withData("""
                        {
                          "channel": "WHATSAPP",
                          "accountId": "20000001-0001-0001-0001-000000000001",
                          "clientMessageUniqueId": "00000011-0011-0011-0011-000000000011",
                          "destination": "19512623062",
                          "message": {
                            "type": "text",
                            "text": "this is a test message"
                          }
                        }
                        """.getBytes())
                .build();

        // when
        rabbitTemplate.convertAndSend(exchangeName, sendMessageRoutingKey, message);

        // then
        await().atMost(1, SECONDS);
        assertEquals(0, messageRepository.findAll().size());
    }

    private MetaMessage getMessageById(Long id) {
        return messageRepository.findById(id).get();
    }
}
