package com.telxira.smsportal.meta.core.usecase;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.MinIoTestContainer;
import com.telxira.smsportal.meta.RabbitMqTestContainer;
import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.*;
import com.telxira.smsportal.meta.outbound.persistence.*;
import com.telxira.smsportal.pricing.core.model.*;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import io.cloudevents.CloudEvent;
import io.cloudevents.jackson.JsonCloudEventData;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.MinIOContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import software.amazon.awssdk.services.s3.S3AsyncClient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.telxira.smsportal.meta.core.model.ChannelType.*;
import static com.telxira.smsportal.meta.core.model.MessageDirection.INCOMING;
import static com.telxira.smsportal.meta.expose.StatusType.DELIVERED;
import static com.telxira.smsportal.meta.expose.StatusType.PARTIALLY_DELIVERED;
import static java.time.Instant.ofEpochMilli;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@Slf4j
class ReceiveWhatsAppMessageUseCaseTest extends ReceiveMessageUseCaseCommons{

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
    protected WebTestClient webClient;

    @Autowired
    private MetaTenantEntityRepository tenantRepository;

    @Autowired
    private MetaAccountEntityRepository accountRepository;

    @Autowired
    private MetaTargetEntityRepository targetRepository;

    @Autowired
    protected MetaMessageEntityRepository messageRepository;

    @Autowired
    private PricingRepository pricingRepository;

    @Autowired
    protected RabbitTemplate rabbitTemplate;

    @Value("${whatsapp.rabbitmq.queues.receive-message.name}")
    protected String receivedMessageQueue;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private S3AsyncClient amazonS3;

    @Value("${attachments.s3.bucket}")
    private String bucketName;

    @Autowired
    private MetaPhoneNumberEntityRepository metaPhoneNumberEntityRepository;

    private final UUID accountExternalId = UUID.randomUUID();
    private final UUID accountExternalId2 = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        try {
            amazonS3.createBucket(builder -> builder.bucket(bucketName)).get();
            amazonS3.putBucketPolicy(policy -> policy.bucket(bucketName).policy(BUCKET_POLICY.formatted(bucketName))).get();
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }

        auditingHandler.setDateTimeProvider(dateTimeProvider);
        when(dateTimeProvider.getNow()).thenReturn(Optional.of(ofEpochMilli(1700487861980L)));

        var tenant = tenantRepository.save(
                new MetaTenant()
                        .setExternalId(UUID.fromString("00000001-0001-0001-0001-000000000001"))
        );
        var tenant2 = tenantRepository.save(
                new MetaTenant()
                        .setExternalId(UUID.fromString("00000001-0001-0001-0001-000000000002"))
        );

        var account = accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(WHATSAPP)
                        .businessAccountId("ba.id.whatsapp")
                        .accessToken("TheAcCeSsToKen")
                        .externalId(accountExternalId)
                        .metaAppId("123321")
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );
        metaPhoneNumberEntityRepository.save(
                new MetaPhoneNumber()
                        .externalId(UUID.fromString("00000002-0002-0002-0002-000000000002"))
                        .source("3142592653589")
                        .account(account)
                        .name("name")
                        .phoneNumber("fake")
        );

        var account2 = accountRepository.save(
                new MetaAccount()
                        .tenant(tenant2)
                        .channel(WHATSAPP)
                        .businessAccountId("2377646965595088")
                        .accessToken("TheAcCeSsToKen")
                        .externalId(accountExternalId2)
                        .metaAppId("123321")
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );

        metaPhoneNumberEntityRepository.save(
                new MetaPhoneNumber()
                        .externalId(UUID.fromString("00000003-0003-0003-0003-000000000003"))
                        .source("2377646965595087")
                        .account(account2)
                        .name("name")
                        .phoneNumber("fake")
        );

        MessageCategoryDefaultPrice price = new MessageCategoryDefaultPrice(
                new BigDecimal("0.1"),
                new BigDecimal("0.2"),
                new BigDecimal("0.3"),
                new BigDecimal("0.4"),
                new BigDecimal("0.5"));


        pricingRepository.save(
                Pricing.builder()
                        .schedule(new PricingSchedule(LocalDate.now().minusDays(1L), LocalDate.now().plusDays(1L)))
                        .country(new Country(48))
                        .businessAccountId("ba.id.whatsapp")
                        .price(price)
                        .build());

        pricingRepository.save(
                Pricing.builder()
                        .schedule(new PricingSchedule(LocalDate.now().minusDays(1L), LocalDate.now().plusDays(1L)))
                        .country(new Country(48))
                        .businessAccountId("ba.id.whatsapp2")
                        .price(price)
                        .build());

        pricingRepository.save(
                Pricing.builder()
                        .schedule(new PricingSchedule(LocalDate.now().minusDays(1L), LocalDate.now().plusDays(1L)))
                        .country(new Country(48))
                        .businessAccountId("2377646965595088")
                        .price(price)
                        .build());
    }

    @AfterEach
    void tearDown() {
        messageRepository.deleteAll();
        targetRepository.deleteAll();
        metaPhoneNumberEntityRepository.deleteAll();
        accountRepository.deleteAll();
        tenantRepository.deleteAll();
        pricingRepository.deleteAll();

    }

    @SneakyThrows
    protected String toString(JsonNode jsonNode) {
        return objectMapper.writeValueAsString(jsonNode);
    }


    protected static MetaMessage withoutIdsAndAccountButWithTargetId(MetaMessage message) {
        return message
                .id(null)
                .metaMessageRate(null)
                .target(message.target()
                        .phoneNumber(null));
    }

    @Test
    public void shouldReceiveWhatsAppTextMessage() throws Exception {
        UUID id = UUID.randomUUID();
        UUID phoneNumberExternalId = UUID.randomUUID();

        var tenant = tenantRepository.save(
                new MetaTenant()
                        .setExternalId(UUID.fromString("00000001-0001-0001-0001-000000000011"))
        );

        var account = accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(WHATSAPP)
                        .businessAccountId("ba.id.whatsapp2")
                        .accessToken("TheAcCeSsToKen")
                        .externalId(id)
                        .metaAppId("123321")
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );

        metaPhoneNumberEntityRepository.save(
                new MetaPhoneNumber()
                        .externalId(phoneNumberExternalId)
                        .source("123456")
                        .account(account)
                        .phoneNumber("fake")
                        .name("name")
        );

        this.webClient
                // when
                .post()
                .uri("/api/whatsapp/webhooks")
                .contentType(APPLICATION_JSON)
                .bodyValue("""
                        {
                          "object": "whatsapp_business_account",
                          "entry": [{
                            "id": "ba.id.whatsapp2",
                            "changes": [{
                              "value": {
                                "messaging_product": "whatsapp",
                                "metadata": {
                                  "display_phone_number": "PHONE-NUMBER",
                                  "phone_number_id": "123456"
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
                // then
                .expectStatus().isOk()
                .expectBody().isEmpty();

        var savedMessage = messageRepository.findByMetaMessageId("msg.id");

        assertTrue(savedMessage.isPresent());

        MetaMessage actual = withoutIdsAndAccountButWithTargetId(savedMessage.get());
        assertEquals(
                new MetaTextMessage()
                        .text("the message body")
                        .externalId(actual.externalId())
                        .target(new MetaTarget()
                                .externalId(actual.target().externalId())
                                .metaDestination(new MetaDestination().destination("+48333333333").countryCode(48))
                                .createdAt(ofEpochMilli(1700487861980L))
                                .updatedAt(ofEpochMilli(1700487861980L))
                                .lastActivity(ofEpochMilli(1700487861980L))
                                .lastMessageReceivedDate(ofEpochMilli(1700487861980L))
                                .id(savedMessage.get().target().id()))
                        .direction(INCOMING)
                        .metaMessageId("msg.id")
                        .recentStatus(DELIVERED)
                        .createdAt(ofEpochMilli(1700487861980L))
                        .updatedAt(ofEpochMilli(1700487861980L)),
                actual
        );

        CloudEvent event = rabbitTemplate.receiveAndConvert(receivedMessageQueue, new ParameterizedTypeReference<>() {
            // empty by design
        });

        assertEquals("com.telxira.sms-portal.events.IncomingMessage", event.getType());

        JSONAssert.assertEquals(
                String.format("""
                        {
                            "clientMessageUniqueId": "%s",
                            "destination": "+48333333333",
                            "channel": "WHATSAPP",
                            "tenantId": "00000001-0001-0001-0001-000000000011",
                            "accountId": "%s",
                            "targetId": %s,
                            "messageTime": 1700487861980,
                            "message": {
                                "type": "text",
                                "text": "the message body"
                            }
                        }
                        """, savedMessage.get().externalId(), id, savedMessage.get().target().externalId().toString()),

                toString(((JsonCloudEventData) event.getData()).getNode()),
                JSONCompareMode.STRICT
        );
    }

    @Test
    public void shouldReceiveWhatsAppImageMessage() throws Exception {
        // given
        uploadFile("test_image.jpg");

        stubFor(
                get(urlPathEqualTo("/666"))
                        .withHeader("Authorization", equalTo("Bearer TheAcCeSsToKen"))
                        .withQueryParam("phone_number_id", equalTo("3142592653589"))
                        .willReturn(okJson(String.format("""
                                {
                                    "id": "666",
                                    "messaging_product": "whatsapp",
                                    "url": "%s",
                                    "mime_type": "image/jpg",
                                    "sha256": "Ha5h",
                                    "file_size": "5789423"
                                }
                                """, minIo.getS3URL() + "/whatsapp-attachments/test_image.jpg")
                        ))
        );

        this.webClient
                // when
                .post()
                .uri("/api/whatsapp/webhooks")
                .contentType(APPLICATION_JSON)
                .bodyValue("""
                        {
                          "object": "whatsapp_business_account",
                          "entry": [{
                            "id": "ba.id.whatsapp",
                            "changes": [{
                              "value": {
                                "messaging_product": "whatsapp",
                                "metadata": {
                                  "display_phone_number": "PHONE-NUMBER",
                                  "phone_number_id": "3142592653589"
                                },
                                "messages": [{
                                  "id": "msg.id",
                                  "from": "48333333333",
                                  "type": "image",
                                  "image": {
                                    "id": "666",
                                    "mime_type": "image/jpg+from_webhook",
                                    "caption": "some caption"
                                  }
                                }]
                              },
                              "field": "messages"
                            }]
                          }]
                        }
                        """)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectBody().isEmpty();

        // expect: saving basic information about the received message
        var savedMessage = messageRepository.findByMetaMessageId("msg.id");

        assertTrue(savedMessage.isPresent());

        MetaMessage actual = withoutIdsAndAccountButWithTargetId(savedMessage.get());
        assertEquals(
                new MetaImageMessage()
                        .mediaId("666")
                        .mimeType("image/jpg+from_webhook")
                        .caption("some caption")
                        .externalId(actual.externalId())
                        .target(new MetaTarget()
                                .externalId(actual.target().externalId())
                                .metaDestination(new MetaDestination().destination("+48333333333").countryCode(48))
                                .createdAt(ofEpochMilli(1700487861980L))
                                .updatedAt(ofEpochMilli(1700487861980L))
                                .lastActivity(ofEpochMilli(1700487861980L))
                                .lastMessageReceivedDate(ofEpochMilli(1700487861980L))
                                .id(savedMessage.get().target().id()))
                        .direction(INCOMING)
                        .metaMessageId("msg.id")
                        .recentStatus(PARTIALLY_DELIVERED)
                        .createdAt(ofEpochMilli(1700487861980L))
                        .updatedAt(ofEpochMilli(1700487861980L)),
                actual
        );

        // expect: sending the received message to queue
        AtomicReference<CloudEvent> eventRef = new AtomicReference<>();
        await()
                .atMost(2, SECONDS)
                .until(() -> {
                    eventRef.set(
                            rabbitTemplate.receiveAndConvert(receivedMessageQueue, new ParameterizedTypeReference<>() {
                                // empty by design
                            }));

                    return eventRef.get() != null;
                });

        assertEquals("com.telxira.sms-portal.events.IncomingMessage", eventRef.get().getType());

        String expected = String.format("""
                        {
                            "clientMessageUniqueId": "%s",
                            "destination": "+48333333333",
                            "channel": "WHATSAPP",
                            "tenantId": "00000001-0001-0001-0001-000000000001",
                            "accountId": %s,
                            "targetId": %s,
                            "messageTime": 1700487861980,
                            "message": {
                                "type": "image",
                                "mediaUrl": "%s",
                                "caption": "some caption",
                                "media": [
                                    {
                                        "mediaUrl": "%s",
                                        "caption": "some caption"
                                    }
                                ]
                            }
                        }
                        """,
                savedMessage.get().externalId(),
                accountExternalId,
                savedMessage.get().target().externalId().toString(),
                "https://example.com/media/" + savedMessage.get().externalId(),
                "https://example.com/media/" + savedMessage.get().externalId());

        JSONAssert.assertEquals(
                expected,
                toString(((JsonCloudEventData) eventRef.get().getData()).getNode()),
                JSONCompareMode.STRICT
        );

        // expect: updating specific information about the received message
        var updatedMessage = messageRepository.findByMetaMessageId("msg.id");

        assertTrue(updatedMessage.isPresent());

        assertEquals(
                new MetaImageMessage()
                        .mediaId("666")
                        .mimeType("image/jpg+from_webhook")
                        .caption("some caption")
                        .originUrl(minIo.getS3URL() + "/whatsapp-attachments/" + savedMessage.get().externalId())
                        .link("https://example.com/media/" + savedMessage.get().externalId())
                        .fileSize(5789423L)
                        .externalId(savedMessage.get().externalId())
                        .target(new MetaTarget()
                                .externalId(savedMessage.get().target().externalId())
                                .metaDestination(new MetaDestination().destination("+48333333333").countryCode(48))
                                .createdAt(ofEpochMilli(1700487861980L))
                                .updatedAt(ofEpochMilli(1700487861980L))
                                .lastActivity(ofEpochMilli(1700487861980L))
                                .lastMessageReceivedDate(ofEpochMilli(1700487861980L))
                                .id(savedMessage.get().target().id()))
                        .direction(INCOMING)
                        .metaMessageId("msg.id")
                        .recentStatus(DELIVERED)
                        .createdAt(ofEpochMilli(1700487861980L))
                        .updatedAt(ofEpochMilli(1700487861980L)),
                withoutIdsAndAccountButWithTargetId(updatedMessage.get())
        );
    }

    @Test
    public void shouldReceiveWhatsAppVideoMessage() throws Exception {

        // given
        uploadFile("test_video.mp4");

        stubFor(
                get(urlPathEqualTo("/666"))
                        .withHeader("Authorization", equalTo("Bearer TheAcCeSsToKen"))
                        .withQueryParam("phone_number_id", equalTo("3142592653589"))
                        .willReturn(okJson(String.format("""
                                {
                                    "id": "666",
                                    "messaging_product": "whatsapp",
                                    "url": "%s",
                                    "mime_type": "video/mp4",
                                    "sha256": "Ha5h",
                                    "file_size": "5789423"
                                }
                                """, minIo.getS3URL() + "/whatsapp-attachments/test_video.mp4")
                        ))
        );

        this.webClient
                // when
                .post()
                .uri("/api/whatsapp/webhooks")
                .contentType(APPLICATION_JSON)
                .bodyValue("""
                        {
                          "object": "whatsapp_business_account",
                          "entry": [{
                            "id": "ba.id.whatsapp",
                            "changes": [{
                              "value": {
                                "messaging_product": "whatsapp",
                                "metadata": {
                                  "display_phone_number": "PHONE-NUMBER",
                                  "phone_number_id": "3142592653589"
                                },
                                "messages": [{
                                  "id": "msg.id",
                                  "from": "48333333333",
                                  "type": "video",
                                  "video": {
                                    "id": "666",
                                    "mime_type": "video/mp4+from_webhook",
                                    "caption": "some caption"
                                  }
                                }]
                              },
                              "field": "messages"
                            }]
                          }]
                        }
                        """)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectBody().isEmpty();

        // expect: saving basic information about the received message
        var savedMessage = messageRepository.findByMetaMessageId("msg.id");

        assertTrue(savedMessage.isPresent());

        assertEquals(
                new MetaVideoMessage()
                        .mediaId("666")
                        .mimeType("video/mp4+from_webhook")
                        .caption("some caption")
                        .externalId(savedMessage.get().externalId())
                        .target(new MetaTarget()
                                .externalId(savedMessage.get().target().externalId())
                                .metaDestination(new MetaDestination().destination("+48333333333").countryCode(48))
                                .createdAt(ofEpochMilli(1700487861980L))
                                .updatedAt(ofEpochMilli(1700487861980L))
                                .lastActivity(ofEpochMilli(1700487861980L))
                                .lastMessageReceivedDate(ofEpochMilli(1700487861980L))
                                .id(savedMessage.get().target().id()))
                        .direction(INCOMING)
                        .metaMessageId("msg.id")
                        .recentStatus(PARTIALLY_DELIVERED)
                        .createdAt(ofEpochMilli(1700487861980L))
                        .updatedAt(ofEpochMilli(1700487861980L)),
                withoutIdsAndAccountButWithTargetId(savedMessage.get())
        );

        // expect: sending the received message to queue
        AtomicReference<CloudEvent> eventRef = new AtomicReference<>();
        await()
                .atMost(1, SECONDS)
                .until(() -> {
                    eventRef.set(
                            rabbitTemplate.receiveAndConvert(receivedMessageQueue, new ParameterizedTypeReference<>() {
                                // empty by design
                            }));

                    return eventRef.get() != null;
                });

        assertEquals("com.telxira.sms-portal.events.IncomingMessage", eventRef.get().getType());

        JSONAssert.assertEquals(
                String.format("""
                        {
                            "clientMessageUniqueId": "%s",
                            "destination": "+48333333333",
                            "channel": "WHATSAPP",
                            "tenantId": "00000001-0001-0001-0001-000000000001",
                            "accountId": %s,
                            "targetId": %s,
                            "messageTime": 1700487861980,
                            "message": {
                                "type": "video",
                                "mediaUrl": "%s",
                                "caption": "some caption",
                                "media": [
                                    {
                                        "mediaUrl": "%s",
                                        "caption": "some caption"
                                    }
                                ]
                            }
                        }
                        """,
                        savedMessage.get().externalId(),
                        accountExternalId,
                        savedMessage.get().target().externalId().toString(),
                        "https://example.com/media/" + savedMessage.get().externalId(),
                        "https://example.com/media/" + savedMessage.get().externalId()),
                toString(((JsonCloudEventData) eventRef.get().getData()).getNode()),
                JSONCompareMode.STRICT
        );

        // expect: updating specific information about the received message
        var updatedMessage = messageRepository.findByMetaMessageId("msg.id");

        assertTrue(updatedMessage.isPresent());

        assertEquals(
                new MetaVideoMessage()
                        .mediaId("666")
                        .mimeType("video/mp4+from_webhook")
                        .caption("some caption")
                        .originUrl(minIo.getS3URL() + "/whatsapp-attachments/" + savedMessage.get().externalId())
                        .link("https://example.com/media/" +savedMessage.get().externalId())
                        .fileSize(5789423L)
                        .externalId(savedMessage.get().externalId())
                        .target(new MetaTarget()
                                .externalId(savedMessage.get().target().externalId())
                                .metaDestination(new MetaDestination().destination("+48333333333").countryCode(48))
                                .createdAt(ofEpochMilli(1700487861980L))
                                .updatedAt(ofEpochMilli(1700487861980L))
                                .lastActivity(ofEpochMilli(1700487861980L))
                                .lastMessageReceivedDate(ofEpochMilli(1700487861980L))
                                .id(savedMessage.get().target().id()))
                        .direction(INCOMING)
                        .metaMessageId("msg.id")
                        .recentStatus(DELIVERED)
                        .createdAt(ofEpochMilli(1700487861980L))
                        .updatedAt(ofEpochMilli(1700487861980L)),
                withoutIdsAndAccountButWithTargetId(updatedMessage.get())
        );
    }

    @Test
    public void shouldReceiveWhatsAppDocumentMessage() throws Exception {
        // given
        uploadFile("test_file.txt");

        stubFor(
                get(urlPathEqualTo("/666"))
                        .withHeader("Authorization", equalTo("Bearer TheAcCeSsToKen"))
                        .withQueryParam("phone_number_id", equalTo("3142592653589"))
                        .willReturn(okJson(String.format("""
                            {
                                "id": "666",
                                "messaging_product": "whatsapp",
                                "url": "%s",
                                "mime_type": "text/plain",
                                "sha256": "Ha5h",
                                "file_size": "5789423"
                            }
                            """, minIo.getS3URL() + "/whatsapp-attachments/test_file.txt")
                        ))
        );

        this.webClient
                // when
                .post()
                .uri("/api/whatsapp/webhooks")
                .contentType(APPLICATION_JSON)
                .bodyValue("""
                    {
                      "object": "whatsapp_business_account",
                      "entry": [{
                        "id": "ba.id.whatsapp",
                        "changes": [{
                          "value": {
                            "messaging_product": "whatsapp",
                            "metadata": {
                              "display_phone_number": "PHONE-NUMBER",
                              "phone_number_id": "3142592653589"
                            },
                            "messages": [{
                              "id": "msg.id",
                              "from": "48333333333",
                              "type": "document",
                              "document": {
                                "id": "666",
                                "mime_type": "text/plain+from_webhook",
                                "filename": "document.txt",
                                "caption": "some caption"
                              }
                            }]
                          },
                          "field": "messages"
                        }]
                      }]
                    }
                    """)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectBody().isEmpty();

        // expect: saving basic information about the received message
        var savedMessage = messageRepository.findByMetaMessageId("msg.id");

        assertTrue(savedMessage.isPresent());

        assertEquals(
                new MetaDocumentMessage()
                        .filename("document.txt")
                        .mediaId("666")
                        .mimeType("text/plain+from_webhook")
                        .caption("some caption")
                        .externalId(savedMessage.get().externalId())
                        .target(new MetaTarget()
                                .externalId(savedMessage.get().target().externalId())
                                .metaDestination(new MetaDestination().destination("+48333333333").countryCode(48))
                                .createdAt(ofEpochMilli(1700487861980L))
                                .updatedAt(ofEpochMilli(1700487861980L))
                                .lastActivity(ofEpochMilli(1700487861980L))
                                .lastMessageReceivedDate(ofEpochMilli(1700487861980L))
                                .id(savedMessage.get().target().id()))
                        .direction(INCOMING)
                        .metaMessageId("msg.id")
                        .recentStatus(PARTIALLY_DELIVERED)
                        .createdAt(ofEpochMilli(1700487861980L))
                        .updatedAt(ofEpochMilli(1700487861980L)),
                withoutIdsAndAccountButWithTargetId(savedMessage.get())
        );

        // expect: sending the received message to queue
        AtomicReference<CloudEvent> eventRef = new AtomicReference<>();
        await()
                .atMost(1, SECONDS)
                .until(() -> {
                    eventRef.set(
                            rabbitTemplate.receiveAndConvert(receivedMessageQueue, new ParameterizedTypeReference<>() {
                                // empty by design
                            }));

                    return eventRef.get() != null;
                });

        assertEquals("com.telxira.sms-portal.events.IncomingMessage", eventRef.get().getType());

        JSONAssert.assertEquals(
                String.format("""
                    {
                        "clientMessageUniqueId": "%s",
                        "destination": "+48333333333",
                        "channel": "WHATSAPP",
                        "tenantId": "00000001-0001-0001-0001-000000000001",
                        "accountId": "%s",
                        "messageTime": 1700487861980,
                        "targetId": %s,
                        "message": {
                            "type": "document",
                            "mediaUrl": "%s",
                            "caption": "some caption",
                            "filename": "document.txt",
                            "media": [
                                {
                                    "mediaUrl": "%s",
                                    "caption": "some caption",
                                    "filename": "document.txt"
                                }
                            ]
                        }
                    }
                    """,
                        savedMessage.get().externalId(),
                        accountExternalId,
                        savedMessage.get().target().externalId().toString(),
                        "https://example.com/media/" + savedMessage.get().externalId(),
                        "https://example.com/media/" + savedMessage.get().externalId()),
                toString(((JsonCloudEventData) eventRef.get().getData()).getNode()),
                JSONCompareMode.STRICT
        );

        // expect: updating specific information about the received message
        var updatedMessage = messageRepository.findByMetaMessageId("msg.id");

        assertTrue(updatedMessage.isPresent());

        assertEquals(
                new MetaDocumentMessage()
                        .filename("document.txt")
                        .mediaId("666")
                        .mimeType("text/plain+from_webhook")
                        .caption("some caption")
                        .originUrl(minIo.getS3URL() + "/whatsapp-attachments/" + savedMessage.get().externalId())
                        .link("https://example.com/media/" + savedMessage.get().externalId())
                        .fileSize(5789423L)
                        .externalId(savedMessage.get().externalId())
                        .target(new MetaTarget()
                                .externalId(savedMessage.get().target().externalId())
                                .metaDestination(new MetaDestination().destination("+48333333333").countryCode(48))
                                .createdAt(ofEpochMilli(1700487861980L))
                                .updatedAt(ofEpochMilli(1700487861980L))
                                .lastActivity(ofEpochMilli(1700487861980L))
                                .lastMessageReceivedDate(ofEpochMilli(1700487861980L))
                                .id(savedMessage.get().target().id()))
                        .direction(INCOMING)
                        .metaMessageId("msg.id")
                        .recentStatus(DELIVERED)
                        .createdAt(ofEpochMilli(1700487861980L))
                        .updatedAt(ofEpochMilli(1700487861980L)),
                withoutIdsAndAccountButWithTargetId(updatedMessage.get())
        );
    }


    @Test
    public void shouldReceiveWhatsAppLocationMessage() throws Exception {
        // given
        uploadFile("test_file.txt");

        stubFor(
                get(urlPathEqualTo("/666"))
                        .withHeader("Authorization", equalTo("Bearer TheAcCeSsToKen"))
                        .withQueryParam("phone_number_id", equalTo("999999"))
                        .willReturn(okJson(String.format("""
                                {
                                    "id": "666",
                                    "messaging_product": "whatsapp",
                                    "url": "%s",
                                    "mime_type": "text/plain",
                                    "sha256": "Ha5h",
                                    "file_size": "5789423"
                                }
                                """, minIo.getS3URL() + "/whatsapp-attachments/test_file.txt")
                        ))
        );

        this.webClient
                // when
                .post()
                .uri("/api/whatsapp/webhooks")
                .contentType(APPLICATION_JSON)
                .bodyValue("""
                        {
                          "object": "whatsapp_business_account",
                          "entry": [{
                            "id": "2377646965595088",
                            "changes": [{
                              "value": {
                                "messaging_product": "whatsapp",
                                "metadata": {
                                  "display_phone_number": "PHONE-NUMBER",
                                  "phone_number_id": "2377646965595087"
                                },
                                "messages": [{
                                  "id": "msg.id",
                                  "from": "48333333333",
                                  "type": "location",
                                  "location": {
                                    "name": "Targowisko Maciej",
                                    "address": "Konstytucji 3 Maja 10, Torun, Kuiavia-Pomerania",
                                    "latitude": "53.022988348114",
                                    "longitude": "18.678386222204"
                                  }
                                }]
                              },
                              "field": "messages"
                            }]
                          }]
                        }
                        """)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectBody().isEmpty();

        // expect: saving basic information about the received message
        var savedMessage = messageRepository.findByMetaMessageId("msg.id");

        assertTrue(savedMessage.isPresent());

        assertEquals(
                new MetaLocationMessage()
                        .name("Targowisko Maciej")
                        .address("Konstytucji 3 Maja 10, Torun, Kuiavia-Pomerania")
                        .latitude("53.022988348114")
                        .longitude("18.678386222204")
                        .externalId(savedMessage.get().externalId())
                        .target(new MetaTarget()
                                .externalId(savedMessage.get().target().externalId())
                                .metaDestination(new MetaDestination().destination("+48333333333").countryCode(48))
                                .createdAt(ofEpochMilli(1700487861980L))
                                .updatedAt(ofEpochMilli(1700487861980L))
                                .lastActivity(ofEpochMilli(1700487861980L))
                                .lastMessageReceivedDate(ofEpochMilli(1700487861980L))
                                .id(savedMessage.get().target().id()))
                        .direction(INCOMING)
                        .metaMessageId("msg.id")
                        .recentStatus(DELIVERED)
                        .createdAt(ofEpochMilli(1700487861980L))
                        .updatedAt(ofEpochMilli(1700487861980L)),
                withoutIdsAndAccountButWithTargetId(savedMessage.get())
        );

        // expect: sending the received message to queue
        AtomicReference<CloudEvent> eventRef = new AtomicReference<>();
        await()
                .atMost(1, SECONDS)
                .until(() -> {
                    eventRef.set(
                            rabbitTemplate.receiveAndConvert(receivedMessageQueue, new ParameterizedTypeReference<>() {
                                // empty by design
                            }));

                    return eventRef.get() != null;
                });

        assertEquals("com.telxira.sms-portal.events.IncomingMessage", eventRef.get().getType());

        JSONAssert.assertEquals(
                String.format("""
                        {
                            "clientMessageUniqueId": %s,
                            "destination": "+48333333333",
                            "channel": "WHATSAPP",
                            "tenantId": "00000001-0001-0001-0001-000000000002",
                            "accountId": %s,
                            "targetId": %s,
                            "messageTime": 1700487861980,
                            "message": {
                                "type": "location",
                                "name": "Targowisko Maciej",
                                "address": "Konstytucji 3 Maja 10, Torun, Kuiavia-Pomerania",
                                "latitude": "53.022988348114",
                                "longitude": "18.678386222204"
                            }
                        }
                        """, savedMessage.get().externalId(), accountExternalId2 ,savedMessage.get().target().externalId().toString()),
                toString(((JsonCloudEventData) eventRef.get().getData()).getNode()),
                JSONCompareMode.STRICT
        );
    }
}
