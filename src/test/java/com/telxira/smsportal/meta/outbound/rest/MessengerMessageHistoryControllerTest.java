package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.meta.MinIoTestContainer;
import com.telxira.smsportal.meta.MockedAuditingEntityListenerConfig;
import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.model.message.typed.*;
import com.telxira.smsportal.meta.inbound.rest.model.MediaAttachmentType;
import com.telxira.smsportal.meta.outbound.persistence.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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
import software.amazon.awssdk.services.s3.S3AsyncClient;
import software.amazon.awssdk.services.s3.model.Bucket;
import software.amazon.awssdk.services.s3.model.S3Object;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static com.telxira.smsportal.meta.core.model.ChannelType.MESSENGER;
import static com.telxira.smsportal.meta.core.model.MessageDirection.INCOMING;
import static com.telxira.smsportal.meta.core.model.MessageDirection.OUTGOING;
import static com.telxira.smsportal.meta.expose.StatusType.*;
import static java.util.UUID.randomUUID;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toSet;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@Testcontainers
@SpringBootTest
@AutoConfigureWebTestClient
@AutoConfigureTestDatabase(replace = NONE)
@Import({
        MockedRabbitMqConfig.class,
        MockedAuditingEntityListenerConfig.class
})
@DirtiesContext
class MessengerMessageHistoryControllerTest {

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
    void shouldGetMessagesForMessenger() {
        // given
        var tenant = createTenant();
        var account = createAccount(tenant);
        var phoneNumber = createPhoneNumber(account);
        var target = createTarget(phoneNumber);
        createMessages(target);

        this.webClient
                // when
                .get().uri(
                        "/api/phone_number/{accountExternalId}/targets/{targetExternalId}/messages",
                        phoneNumber.externalId(), target.externalId()
                ).exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody().json("""
                        {
                          "content": [
                            {
                              "id": "00000000-5555-0000-0000-000000000000",
                              "phoneNumber":"48123123123",
                              "metaMessageId": "messenger.6",
                              "direction": "incoming",
                              "type": "image",
                              "message": {
                                "images": [
                                  {
                                    "mediaUrl": "https://example.com/image.jpg"
                                  },
                                  {
                                    "mediaUrl": "https://example.com/image.jpg"
                                  },
                                  {
                                    "mediaUrl": "https://example.com/image.jpg"
                                  },
                                  {
                                    "mediaUrl": "https://example.com/image.jpg"
                                  },
                                  {
                                    "mediaUrl": "https://example.com/image.jpg"
                                  }
                                ]
                              },
                              "status": "NEW",
                              "createdAt": "2023-10-12T11:45:55.072413Z",
                              "createdAtTimestamp": 1697111155072,
                              "updatedAt": "2023-10-12T12:45:55.072413Z",
                              "updatedAtTimestamp": 1697114755072
                            },
                            {
                              "id": "00000000-4444-0000-0000-000000000000",
                              "phoneNumber":"48123123123",
                              "metaMessageId": "messenger.5",
                              "direction": "incoming",
                              "type": "document",
                              "message": {
                                "mediaUrl": "https://example.com/document.doc",
                                "filename": "document.doc"
                              },
                              "status": "DELIVERED",
                              "createdAt": "2023-10-12T11:44:55.072413Z",
                              "createdAtTimestamp": 1697111095072,
                              "updatedAt": "2023-10-12T12:44:55.072413Z",
                              "updatedAtTimestamp": 1697114695072
                            },
                            {
                              "id": "00000000-3333-0000-0000-000000000000",
                               "phoneNumber":"48123123123",
                              "metaMessageId": "messenger.4",
                              "direction": "outgoing",
                              "type": "video",
                              "message": {
                                "mediaUrl": "https://example.com/video.mp4"
                              },
                              "status": "SENT",
                              "createdAt": "2023-10-12T11:43:55.072413Z",
                              "createdAtTimestamp": 1697111035072,
                              "updatedAt": "2023-10-12T12:43:55.072413Z",
                              "updatedAtTimestamp": 1697114635072
                            },
                            {
                              "id": "00000000-2222-0000-0000-000000000111",
                               "phoneNumber":"48123123123",
                              "metaMessageId": "messenger.2",
                              "direction": "incoming",
                              "type": "image",
                              "message": {
                                "mediaUrl": "https://example.com/image.jpg"
                              },
                              "status": "READ",
                              "createdAt": "2023-10-12T11:42:55.072413Z",
                              "createdAtTimestamp": 1697110975072,
                              "updatedAt": "2023-10-12T12:42:55.072413Z",
                              "updatedAtTimestamp": 1697114575072
                            },
                            {
                              "id": "00000000-1111-0000-0000-000000000000",
                               "phoneNumber":"48123123123",
                              "metaMessageId": "messenger.1",
                              "direction": "outgoing",
                              "type": "text",
                              "message": {
                                "text": "this is a text message"
                              },
                              "status": "NEW",
                              "createdAt": "2023-10-12T11:41:55.072413Z",
                              "createdAtTimestamp": 1697110915072,
                              "updatedAt": "2023-10-12T12:41:55.072413Z",
                              "updatedAtTimestamp": 1697114515072
                            }
                          ],
                          "pageable": {
                            "pageNumber": 0,
                            "pageSize": 20,
                            "sort": {
                              "empty": false,
                              "unsorted": false,
                              "sorted": true
                            },
                            "offset": 0,
                            "paged": true,
                            "unpaged": false
                          },
                          "last": true,
                          "totalPages": 1,
                          "totalElements": 5,
                          "sort": {
                            "empty": false,
                            "unsorted": false,
                            "sorted": true
                          },
                          "first": true,
                          "number": 0,
                          "size": 20,
                          "numberOfElements": 5,
                          "empty": false
                        }
                        """, true);
    }

    private MetaPhoneNumber createPhoneNumber(MetaAccount account) {
        return metaPhoneNumberEntityRepository.save(
                new MetaPhoneNumber().account(account).externalId(randomUUID()).source("314259284394").phoneNumber("fake")
                        .name("name"));
    }

    private void createMessages(MetaTarget target) {
        Stream.of(
                new MetaTextMessage()
                        .text("this is a text message")
                        .target(target)
                        .externalId(UUID.fromString("00000000-1111-0000-0000-000000000000"))
                        .metaMessageId("messenger.1")
                        .metaMessageContextId("contextId1")
                        .direction(OUTGOING)
                        .recentStatus(NEW)
                        .createdAt(Instant.parse("2023-10-12T11:41:55.072413Z"))
                        .updatedAt(Instant.parse("2023-10-12T12:41:55.072413Z")),
                new MetaImageMessage()
                        .originUrl("https://example.com/image.jpg")
                        .link("https://example.com/image.jpg")
                        .target(target)
                        .externalId(UUID.fromString("00000000-2222-0000-0000-000000000111"))
                        .metaMessageId("messenger.2")
                        .metaMessageContextId("contextId2")
                        .direction(INCOMING)
                        .recentStatus(READ)
                        .createdAt(Instant.parse("2023-10-12T11:42:55.072413Z"))
                        .updatedAt(Instant.parse("2023-10-12T12:42:55.072413Z")),
                new MetaVideoMessage()
                        .link("https://example.com/video.mp4")
                        .target(target)
                        .externalId(UUID.fromString("00000000-3333-0000-0000-000000000000"))
                        .metaMessageContextId("contextId4")
                        .metaMessageId("messenger.4")
                        .direction(OUTGOING)
                        .recentStatus(SENT)
                        .createdAt(Instant.parse("2023-10-12T11:43:55.072413Z"))
                        .updatedAt(Instant.parse("2023-10-12T12:43:55.072413Z")),
                new MetaDocumentMessage()
                        .filename("document.doc")
                        .link("https://example.com/document.doc")
                        .metaMessageContextId("contextId5")
                        .target(target)
                        .externalId(UUID.fromString("00000000-4444-0000-0000-000000000000"))
                        .metaMessageId("messenger.5")
                        .direction(INCOMING)
                        .recentStatus(DELIVERED)
                        .createdAt(Instant.parse("2023-10-12T11:44:55.072413Z"))
                        .updatedAt(Instant.parse("2023-10-12T12:44:55.072413Z")),
                new MetaImageMessage()
                        .attachments(getMediaAttachments(MediaAttachmentType.IMAGE, 5))
                        .metaMessageContextId("contextId6")
                        .target(target)
                        .externalId(UUID.fromString("00000000-5555-0000-0000-000000000000"))
                        .metaMessageId("messenger.6")
                        .direction(INCOMING)
                        .recentStatus(NEW)
                        .createdAt(Instant.parse("2023-10-12T11:45:55.072413Z"))
                        .updatedAt(Instant.parse("2023-10-12T12:45:55.072413Z")),
                new MetaTextMessage()
                        .text("this is a campaign text message")
                        .target(target)
                        .externalId(UUID.fromString("00000000-6666-0000-0000-000000000000"))
                        .metaMessageId("messenger.7")
                        .metaMessageContextId("contextId7")
                        .direction(OUTGOING)
                        .recentStatus(NEW)
                        .createdAt(Instant.parse("2023-10-12T11:46:55.072413Z"))
                        .updatedAt(Instant.parse("2023-10-12T12:46:55.072413Z"))
                        .campaignId(123L)
        ).forEach(messageRepository::save);
    }

    private List<MediaAttachment> getMediaAttachments(MediaAttachmentType type, int amount) {
        return IntStream.range(0, amount)
                .mapToObj(index -> MediaAttachment.builder()
                        .id(UUID.fromString("11111111-4444-0000-0000-00000000000" + index))
                        .type(type)
                        .link("https://example.com/image.jpg")
                        .build())
                .collect(toList());
    }


    private MetaTarget createTarget(MetaPhoneNumber phoneNumber) {
        return targetRepository.save(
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
    }

    private MetaAccount createAccount(MetaTenant tenant) {
        return accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(MESSENGER)
                        .businessAccountId("ba.id9032")
                        .accessToken("TheAcCeSsToKen")
                        .metaAppId("123321")
                        .externalId(UUID.randomUUID())
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );
    }

    private MetaTenant createTenant() {
        return tenantRepository.save(
                new MetaTenant()
                        .setExternalId(randomUUID())
        );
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
}
