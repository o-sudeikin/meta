package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.meta.MinIoTestContainer;
import com.telxira.smsportal.meta.MockedAuditingEntityListenerConfig;
import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.*;
import com.telxira.smsportal.meta.outbound.fileservice.FileService;
import com.telxira.smsportal.meta.outbound.persistence.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.MinIOContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import reactor.core.publisher.Flux;
import software.amazon.awssdk.services.s3.S3AsyncClient;
import software.amazon.awssdk.services.s3.model.Bucket;
import software.amazon.awssdk.services.s3.model.S3Object;

import java.nio.ByteBuffer;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static com.telxira.smsportal.meta.core.model.MessageDirection.INCOMING;
import static com.telxira.smsportal.meta.core.model.MessageDirection.OUTGOING;
import static com.telxira.smsportal.meta.expose.StatusType.*;
import static java.util.UUID.randomUUID;
import static java.util.concurrent.TimeUnit.SECONDS;
import static java.util.stream.Collectors.toSet;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.http.MediaType.TEXT_PLAIN_VALUE;

@Testcontainers
@SpringBootTest
@AutoConfigureWebTestClient
@AutoConfigureTestDatabase(replace = NONE)
@Import({
        MockedRabbitMqConfig.class,
        MockedAuditingEntityListenerConfig.class
})
@DirtiesContext
class WhatsAppMessageHistoryControllerTest {

    @Container
    private static final MinIOContainer minIo = MinIoTestContainer.createMinIo();
    @Autowired
    private MetaPhoneNumberEntityRepository metaPhoneNumberEntityRepository;

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        MinIoTestContainer.registerProperties(registry, minIo);
    }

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
    private FileService fileService;

    @Autowired
    private S3AsyncClient amazonS3;

    @Value("${attachments.s3.bucket}")
    private String bucketName;

    @AfterEach
    void tearDown() {
        messageRepository.deleteAll();
        targetRepository.deleteAll();
        accountRepository.deleteAll();
        tenantRepository.deleteAll();
    }

    @BeforeEach
    void setup() throws Exception {
        recreateBucket();
    }

    @Test
    @WithMockUser
    public void shouldGetTargetsForAccount() {
        // given
        var tenant = tenantRepository.save(
                new MetaTenant()
                        .setExternalId(randomUUID())
        );
        var account = accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(WHATSAPP)
                        .businessAccountId("ba.id")
                        .accessToken("TheAcCeSsToKen")
                        .metaAppId("123321")
                        .externalId(UUID.randomUUID())
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );
        var phoneNumber = metaPhoneNumberEntityRepository.save(
                new MetaPhoneNumber()
                        .account(account)
                        .source(randomUUID().toString())
                        .externalId(randomUUID())
                        .phoneNumber("fake")
                        .name("name")
        );
        targetRepository.save(
                new MetaTarget()
                        .externalId(UUID.fromString("10000000-0000-0000-0000-000000000000"))
                        .phoneNumber(phoneNumber)
                        .lastMessageReceivedDate(Instant.parse("2022-12-30T10:00:00Z"))
                        .lastActivity(Instant.parse("2022-12-30T10:00:00Z"))
                        .metaDestination(
                                new MetaDestination()
                                        .countryCode(48)
                                        .destination("48123123123")
                        )
        );
        targetRepository.save(
                new MetaTarget()
                        .externalId(UUID.fromString("20000000-0000-0000-0000-000000000000"))
                        .phoneNumber(phoneNumber)
                        .lastMessageReceivedDate(Instant.parse("2023-12-30T10:00:00Z"))
                        .lastActivity(Instant.parse("2023-12-30T10:00:00Z"))
                        .metaDestination(
                                new MetaDestination()
                                        .countryCode(48)
                                        .destination("48345345345")
                        )
        );

        targetRepository.save(
                new MetaTarget()
                        .externalId(UUID.fromString("30000000-0000-0000-0000-000000000000"))
                        .phoneNumber(phoneNumber)
                        .lastMessageReceivedDate(Instant.parse("2021-12-30T10:00:00Z"))
                        .lastActivity(Instant.parse("2021-12-30T10:00:00Z"))
                        .metaDestination(
                                new MetaDestination()
                                        .countryCode(48)
                                        .destination("4821374156")
                        )
        );

        this.webClient
                // when
                .get().uri("/api/phone_number/{accountExternalId}/targets", phoneNumber.externalId()).exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody().json("""
                        {
                            "content": [
                                {
                                    "id": "20000000-0000-0000-0000-000000000000",
                                    "destination": "48345345345",
                                    "lastReceivedMessageAt": "2023-12-30T10:00:00Z",
                                    "customerServiceWindowEnd": "2023-12-31T10:00:00Z"
                                },
                                {
                                    "id": "10000000-0000-0000-0000-000000000000",
                                    "destination": "48123123123",
                                    "lastReceivedMessageAt": "2022-12-30T10:00:00Z",
                                    "customerServiceWindowEnd": "2022-12-31T10:00:00Z"
                                },
                                {
                                    "id": "30000000-0000-0000-0000-000000000000",
                                    "destination": "4821374156",
                                    "lastReceivedMessageAt": "2021-12-30T10:00:00Z",
                                    "customerServiceWindowEnd": "2021-12-31T10:00:00Z"
                                }
                            ],
                            "pageable": {
                                "pageNumber": 0,
                                "pageSize": 20,
                                "sort": {
                                    "empty": false,
                                    "sorted": true,
                                    "unsorted": false
                                },
                                "offset": 0,
                                "paged": true,
                                "unpaged": false
                            },
                            "last": true,
                            "totalPages": 1,
                            "totalElements": 3,
                            "size": 20,
                            "number": 0,
                            "sort": {
                                "empty": false,
                                "sorted": true,
                                "unsorted": false
                            },
                            "first": true,
                            "numberOfElements": 3,
                            "empty": false
                        }
                        """, true);
    }

    @Test
    @WithMockUser
    public void shouldGetAllTargetsForAccount() {
        // given
        var tenant = tenantRepository.save(
                new MetaTenant()
                        .setExternalId(randomUUID())
        );
        var account = accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(WHATSAPP)
                        .businessAccountId("ba.id")
                        .accessToken("TheAcCeSsToKen")
                        .metaAppId("123321")
                        .externalId(UUID.randomUUID())
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );
        var phoneNumber = metaPhoneNumberEntityRepository.save(
                new MetaPhoneNumber()
                        .account(account)
                        .source("31425923")
                        .externalId(randomUUID())
                        .phoneNumber("fake")
                        .name("name")
        );
        targetRepository.save(
                new MetaTarget()
                        .externalId(UUID.fromString("10000000-0000-0000-0000-000000000000"))
                        .phoneNumber(phoneNumber)
                        .lastMessageReceivedDate(Instant.parse("2022-12-30T10:00:00Z"))
                        .lastActivity(Instant.parse("2022-12-30T10:00:00Z"))
                        .metaDestination(
                                new MetaDestination()
                                        .countryCode(48)
                                        .destination("48123123123")
                        )
        );
        targetRepository.save(
                new MetaTarget()
                        .externalId(UUID.fromString("20000000-0000-0000-0000-000000000000"))
                        .phoneNumber(phoneNumber)
                        .lastMessageReceivedDate(Instant.parse("2023-12-30T10:00:00Z"))
                        .lastActivity(Instant.parse("2023-12-30T10:00:00Z"))
                        .metaDestination(
                                new MetaDestination()
                                        .countryCode(48)
                                        .destination("48345345345")
                        )
        );

        targetRepository.save(
                new MetaTarget()
                        .externalId(UUID.fromString("30000000-0000-0000-0000-000000000000"))
                        .phoneNumber(phoneNumber)
                        .lastMessageReceivedDate(Instant.parse("2021-12-30T10:00:00Z"))
                        .lastActivity(Instant.parse("2021-12-30T10:00:00Z"))
                        .metaDestination(
                                new MetaDestination()
                                        .countryCode(48)
                                        .destination("4821374156")
                        )
        );

        this.webClient
                // when
                .get().uri("/api/phone_number/{accountExternalId}/targets/all", phoneNumber.externalId()).exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody().json("""
                        [
                            {
                                "id": "20000000-0000-0000-0000-000000000000",
                                "destination": "48345345345",
                                "lastReceivedMessageAt": "2023-12-30T10:00:00Z",
                                "customerServiceWindowEnd": "2023-12-31T10:00:00Z"
                            },
                            {
                                "id": "10000000-0000-0000-0000-000000000000",
                                "destination": "48123123123",
                                "lastReceivedMessageAt": "2022-12-30T10:00:00Z",
                                "customerServiceWindowEnd": "2022-12-31T10:00:00Z"
                            },
                            {
                                "id": "30000000-0000-0000-0000-000000000000",
                                "destination": "4821374156",
                                "lastReceivedMessageAt": "2021-12-30T10:00:00Z",
                                "customerServiceWindowEnd": "2021-12-31T10:00:00Z"
                            }
                        ]
                        """, true);
    }

    @Test
    @WithMockUser
    public void shouldGetMessagesForTarget() {
        // given
        var tenant = tenantRepository.save(
                new MetaTenant()
                        .setExternalId(UUID.fromString("00000000-1111-0000-0000-000000000000"))
        );
        var account = accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(WHATSAPP)
                        .businessAccountId("00000000-1111-0000-0000-000000000000")
                        .accessToken("TheAcCeSsToKen")
                        .metaAppId("123321")
                        .externalId(UUID.randomUUID())
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );
        var phoneNumber = metaPhoneNumberEntityRepository.save(
                new MetaPhoneNumber()
                        .account(account)
                        .source("31425924")
                        .externalId(UUID.fromString("00000000-1111-0000-0000-000000000000"))
                        .phoneNumber("fake")
                        .name("name")
        );
        var target = targetRepository.save(
                new MetaTarget()
                        .externalId(randomUUID())
                        .phoneNumber(phoneNumber)
                        .metaDestination(
                                new MetaDestination()
                                        .countryCode(48)
                                        .destination("48123123123")
                        )
                        .lastMessageReceivedDate(Instant.parse("2022-12-31T23:00:00Z"))
                        .lastActivity(Instant.parse("2022-12-31T23:00:00Z"))
        );
        Stream.of(
                new MetaTextMessage()
                        .text("this is a text message")
                        .target(target)
                        .externalId(UUID.fromString("00000000-1111-0000-0000-000000000000"))
                        .metaMessageId("wamid.1")
                        .direction(OUTGOING)
                        .recentStatus(PREPARED)
                        .createdAt(Instant.parse("2023-10-12T11:41:55.072413Z"))
                        .updatedAt(Instant.parse("2023-10-12T12:41:55.072413Z")),
                new MetaImageMessage()
                        .mediaId("222")
                        .link("https://example.com/image.jpg")
                        .caption("sample JPG image")
                        .target(target)
                        .externalId(UUID.fromString("00000000-2222-0000-0000-000000000000"))
                        .metaMessageId("wamid.2")
                        .direction(INCOMING)
                        .recentStatus(NEW)
                        .createdAt(Instant.parse("2023-10-12T11:42:55.072413Z"))
                        .updatedAt(Instant.parse("2023-10-12T12:42:55.072413Z")),
                new MetaVideoMessage()
                        .mediaId("333")
                        .link("https://example.com/video.mp4")
                        .caption("sample MP4 video")
                        .target(target)
                        .externalId(UUID.fromString("00000000-3333-0000-0000-000000000000"))
                        .metaMessageId("wamid.3")
                        .direction(OUTGOING)
                        .recentStatus(SENT)
                        .createdAt(Instant.parse("2023-10-12T11:43:55.072413Z"))
                        .updatedAt(Instant.parse("2023-10-12T12:43:55.072413Z")),
                new MetaDocumentMessage()
                        .filename("document.doc")
                        .mediaId("444")
                        .link("https://example.com/document.doc")
                        .caption("sample DOC file")
                        .target(target)
                        .externalId(UUID.fromString("00000000-4444-0000-0000-000000000000"))
                        .metaMessageId("wamid.4")
                        .direction(INCOMING)
                        .recentStatus(DELIVERED)
                        .createdAt(Instant.parse("2023-10-12T11:44:55.072413Z"))
                        .updatedAt(Instant.parse("2023-10-12T12:44:55.072413Z")),
                new MetaLocationMessage()
                        .name("sample location")
                        .address("sample address")
                        .latitude("111")
                        .longitude("222")
                        .target(target)
                        .externalId(UUID.fromString("00000000-5555-0000-0000-000000000000"))
                        .metaMessageId("wamid.5")
                        .direction(OUTGOING)
                        .recentStatus(READ)
                        .createdAt(Instant.parse("2023-10-12T11:45:55.072413Z"))
                        .updatedAt(Instant.parse("2023-10-12T12:45:55.072413Z")),
                new MetaInteractiveMessage()
                        .jsonContent("""
                                {
                                    "type": "button",
                                    "action": {
                                        "buttons": [
                                            {
                                                "type": "reply",
                                                "reply": {
                                                    "id": "UNIQUE_BUTTON_ID_1",
                                                    "title": "BUTTON_TITLE_1"
                                                }
                                            }
                                        ]
                                    },
                                    "header": {
                                        "type": "image",
                                        "image": {
                                            "link": "https://example.com/image.png"
                                        }
                                    },
                                    "body": {
                                        "text": "BUTTON_TEXT"
                                    }
                                }
                                """)
                        .target(target)
                        .externalId(UUID.fromString("00000000-6666-0000-0000-000000000000"))
                        .metaMessageId("wamid.6")
                        .direction(OUTGOING)
                        .recentStatus(SENT)
                        .createdAt(Instant.parse("2023-10-12T11:46:55.072413Z"))
                        .updatedAt(Instant.parse("2023-10-12T12:46:55.072413Z")),
                new MetaInteractiveMessage()
                        .jsonContent("""
                                {
                                    "type": "button_reply",
                                    "buttonReply": {
                                        "id": "UNIQUE_BUTTON_ID_1",
                                        "title": "BUTTON_TITLE_1"
                                    }
                                }
                                """)
                        .target(target)
                        .externalId(UUID.fromString("00000000-7777-0000-0000-000000000000"))
                        .metaMessageId("wamid.7")
                        .direction(INCOMING)
                        .recentStatus(DELIVERED)
                        .createdAt(Instant.parse("2023-10-12T11:47:55.072413Z"))
                        .updatedAt(Instant.parse("2023-10-12T12:47:55.072413Z")),
                new MetaTextMessage()
                        .text("this is a campaign text message")
                        .target(target)
                        .externalId(UUID.fromString("00000000-8888-0000-0000-000000000000"))
                        .metaMessageId("wamid.8")
                        .direction(OUTGOING)
                        .recentStatus(PREPARED)
                        .createdAt(Instant.parse("2023-10-12T11:41:55.072413Z"))
                        .updatedAt(Instant.parse("2023-10-12T12:41:55.072413Z"))
                        .campaignId(2137L)
        ).forEach(messageRepository::save);

        this.webClient
                // when
                .get().uri(
                        "/api/phone_number/{accountExternalId}/targets/{targetExternalId}/messages?page={page}&size={size}",
                        phoneNumber.externalId(), target.externalId(), 0, 4
                ).exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody().json("""
                        {
                            "content": [
                                {
                                    "id": "00000000-7777-0000-0000-000000000000",
                                    "phoneNumber":"48123123123",
                                    "metaMessageId": "wamid.7",
                                    "direction": "incoming",
                                    "type": "interactive",
                                    "message": {
                                        "type": "button_reply",
                                        "buttonReply": {
                                            "id": "UNIQUE_BUTTON_ID_1",
                                            "title": "BUTTON_TITLE_1"
                                        }
                                    },
                                    "status": "DELIVERED",
                                    "createdAt": "2023-10-12T11:47:55.072413Z",
                                    "createdAtTimestamp": 1697111275072,
                                    "updatedAt": "2023-10-12T12:47:55.072413Z",
                                    "updatedAtTimestamp": 1697114875072
                                },
                                {
                                    "id": "00000000-6666-0000-0000-000000000000",
                                    "phoneNumber":"48123123123",
                                    "metaMessageId": "wamid.6",
                                    "direction": "outgoing",
                                    "type": "interactive",
                                    "message": {
                                        "type": "button",
                                        "action": {
                                            "buttons": [
                                                {
                                                    "type": "reply",
                                                    "reply": {
                                                        "id": "UNIQUE_BUTTON_ID_1",
                                                        "title": "BUTTON_TITLE_1"
                                                    }
                                                }
                                            ]
                                        },
                                        "header": {
                                            "type": "image",
                                            "image": {
                                                "link": "https://example.com/image.png"
                                            }
                                        },
                                        "body": {
                                            "text": "BUTTON_TEXT"
                                        }
                                    },
                                    "status": "SENT",
                                    "createdAt": "2023-10-12T11:46:55.072413Z",
                                    "createdAtTimestamp": 1697111215072,
                                    "updatedAt": "2023-10-12T12:46:55.072413Z",
                                    "updatedAtTimestamp": 1697114815072
                                },
                                {
                                    "id": "00000000-5555-0000-0000-000000000000",
                                    "phoneNumber":"48123123123",
                                    "metaMessageId": "wamid.5",
                                    "direction": "outgoing",
                                    "type": "location",
                                    "message": {
                                        "name": "sample location",
                                        "address": "sample address",
                                        "latitude": "111",
                                        "longitude": "222"
                                    },
                                    "status": "READ",
                                    "createdAt": "2023-10-12T11:45:55.072413Z",
                                    "createdAtTimestamp": 1697111155072,
                                    "updatedAt": "2023-10-12T12:45:55.072413Z",
                                    "updatedAtTimestamp": 1697114755072
                                },
                                {
                                    "id": "00000000-4444-0000-0000-000000000000",
                                    "phoneNumber":"48123123123",
                                    "metaMessageId": "wamid.4",
                                    "direction": "incoming",
                                    "type": "document",
                                    "message": {
                                        "mediaId": "444",
                                        "mediaUrl": "https://example.com/document.doc",
                                        "caption": "sample DOC file",
                                        "filename": "document.doc"
                                    },
                                    "status": "DELIVERED",
                                    "createdAt": "2023-10-12T11:44:55.072413Z",
                                    "createdAtTimestamp": 1697111095072,
                                    "updatedAt": "2023-10-12T12:44:55.072413Z",
                                    "updatedAtTimestamp": 1697114695072
                                }
                            ],
                            "pageable": {
                                "pageNumber": 0,
                                "pageSize": 4,
                                "sort": {
                                    "empty": false,
                                    "unsorted": false,
                                    "sorted": true
                                },
                                "offset": 0,
                                "paged": true,
                                "unpaged": false
                            },
                            "totalElements": 7,
                            "totalPages": 2,
                            "last": false,
                            "size": 4,
                            "number": 0,
                            "sort": {
                                "empty": false,
                                "unsorted": false,
                                "sorted": true
                            },
                            "first": true,
                            "numberOfElements": 4,
                            "empty": false
                        }
                        """, true);

        this.webClient
                // when
                .get().uri(
                        "/api/phone_number/{accountExternalId}/targets/{targetExternalId}/messages?page={page}&size={size}",
                        phoneNumber.externalId(), target.externalId(), 1, 4
                ).exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody().json("""
                        {
                            "content": [
                                {
                                    "id": "00000000-3333-0000-0000-000000000000",
                                    "phoneNumber":"48123123123",
                                    "metaMessageId": "wamid.3",
                                    "direction": "outgoing",
                                    "type": "video",
                                    "message": {
                                        "mediaId": "333",
                                        "mediaUrl": "https://example.com/video.mp4",
                                        "caption": "sample MP4 video"
                                    },
                                    "status": "SENT",
                                    "createdAt": "2023-10-12T11:43:55.072413Z",
                                    "createdAtTimestamp": 1697111035072,
                                    "updatedAt": "2023-10-12T12:43:55.072413Z",
                                    "updatedAtTimestamp": 1697114635072
                                },
                                {
                                    "id": "00000000-2222-0000-0000-000000000000",
                                    "phoneNumber":"48123123123",
                                    "metaMessageId": "wamid.2",
                                    "direction": "incoming",
                                    "type": "image",
                                    "message": {
                                        "mediaId": "222",
                                        "mediaUrl": "https://example.com/image.jpg",
                                        "caption": "sample JPG image"
                                    },
                                    "status": "NEW",
                                    "createdAt": "2023-10-12T11:42:55.072413Z",
                                    "createdAtTimestamp": 1697110975072,
                                    "updatedAt": "2023-10-12T12:42:55.072413Z",
                                    "updatedAtTimestamp": 1697114575072
                                },
                                {
                                    "id": "00000000-1111-0000-0000-000000000000",
                                    "phoneNumber":"48123123123",
                                    "metaMessageId": "wamid.1",
                                    "direction": "outgoing",
                                    "type": "text",
                                    "message": {
                                        "text": "this is a text message"
                                    },
                                    "status": "PREPARED",
                                    "createdAt": "2023-10-12T11:41:55.072413Z",
                                    "createdAtTimestamp": 1697110915072,
                                    "updatedAt": "2023-10-12T12:41:55.072413Z",
                                    "updatedAtTimestamp": 1697114515072
                                }
                            ],
                            "pageable": {
                                "pageNumber": 1,
                                "pageSize": 4,
                                "sort": {
                                    "empty": false,
                                    "unsorted": false,
                                    "sorted": true
                                },
                                "offset": 4,
                                "paged": true,
                                "unpaged": false
                            },
                            "totalElements": 7,
                            "totalPages": 2,
                            "last": true,
                            "size": 4,
                            "number": 1,
                            "sort": {
                                "empty": false,
                                "unsorted": false,
                                "sorted": true
                            },
                            "first": false,
                            "numberOfElements": 3,
                            "empty": false
                        }
                        """, true);
    }

    @WithMockUser
    @ParameterizedTest
    @CsvSource(
            {
                    "555-555-5555,WHATSAPP", // Whatsapp destination
            }
    )
    public void shouldDeleteMessageFromHistory(String destination, ChannelType channel) throws Exception {
        // given
        var tenant = tenantRepository.save(
                new MetaTenant()
                        .setExternalId(randomUUID())
        );
        var account = accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(channel)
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
                        .source("31425925")
                        .externalId(randomUUID())
                        .name("fake")
                        .phoneNumber("fake")
        );
        var target = targetRepository.save(
                new MetaTarget()
                        .externalId(randomUUID())
                        .phoneNumber(phoneNumber)
                        .lastMessageReceivedDate(Instant.parse("2022-12-31T23:00:00Z"))
                        .lastActivity(Instant.parse("2022-12-31T23:00:00Z"))
                        .metaDestination(
                                new MetaDestination()
                                        .countryCode(48)
                                        .destination(destination)
                        )
        );
        var message1 = messageRepository.save(
                new MetaTextMessage()
                        .text("this is a text message")
                        .target(target)
                        .externalId(randomUUID())
                        .metaMessageId("wamid.1")
                        .direction(OUTGOING)
                        .recentStatus(PREPARED)
        );
        var internalUrl = uploadFile(channel + "wamid.2");
        var message2 = messageRepository.save(
                new MetaDocumentMessage()
                        .filename("plain.txt")
                        .mediaId("222")
                        .link("https://example.com/the.document.txt")
                        .originUrl(internalUrl)
                        .caption("sample TEXT file")
                        .target(target)
                        .externalId(randomUUID())
                        .metaMessageId(channel + "wamid.2")
                        .direction(INCOMING)
                        .recentStatus(DELIVERED)
        );
        var message3 = messageRepository.save(
                new MetaLocationMessage()
                        .name("sample location")
                        .address("sample address")
                        .latitude("111")
                        .longitude("222")
                        .target(target)
                        .externalId(randomUUID())
                        .metaMessageId("wamid.3")
                        .direction(OUTGOING)
                        .recentStatus(READ)
        );

        // expect
        assertEquals(Set.of(message1, message2, message3), getSavedMessages());
        assertEquals(Set.of(channel + "wamid.2"), getStoredFileNames());

        this.webClient
                // when
                .delete().uri(
                        "/api/phone_number/{accountExternalId}/targets/{targetExternalId}/messages/{messageExternalId}",
                        phoneNumber.externalId(), target.externalId(), message1.externalId()
                ).exchange()
                // then
                .expectStatus().isNoContent()
                .expectBody().isEmpty();

        // expect
        assertEquals(Set.of(message2, message3), getSavedMessages());

        this.webClient
                // when
                .delete().uri(
                        "/api/phone_number/{accountExternalId}/targets/{targetExternalId}/messages/{messageExternalId}",
                        phoneNumber.externalId(), target.externalId(), message2.externalId()
                ).exchange()
                // then
                .expectStatus().isNoContent()
                .expectBody().isEmpty();

        // expect
        assertEquals(Set.of(message3), getSavedMessages());
        await().atMost(1, SECONDS).until(() -> getStoredFileNames().isEmpty());
    }

    private String uploadFile(String filename) {
        return fileService.uploadFile(
                Flux.fromIterable(List.of(ByteBuffer.wrap("this is a file content".getBytes()))),
                TEXT_PLAIN_VALUE,
                filename
        ).block();
    }

    private Set<String> getStoredFileNames() throws Exception {
        return amazonS3.listObjectsV2(builder -> builder.bucket(bucketName)).get().contents().stream()
                .map(S3Object::key)
                .collect(toSet());
    }

    private void recreateBucket() throws Exception {
        Set<String> buckets = amazonS3.listBuckets().get().buckets().stream().map(Bucket::name).collect(toSet());

        if (!buckets.contains(bucketName)) {
            amazonS3.createBucket(builder -> builder.bucket(bucketName));
        } else {
            for (String storedObject : getStoredFileNames()) {
                amazonS3.deleteObject(builder -> builder.key(storedObject).bucket(bucketName)).get();
            }
        }
    }

    private Set<? extends MetaMessage> getSavedMessages() {
        return Set.copyOf(messageRepository.findAll());
    }
}
