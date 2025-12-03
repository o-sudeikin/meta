package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.MockedAuditingEntityListenerConfig;
import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.model.message.typed.MetaDocumentMessage;
import com.telxira.smsportal.meta.outbound.persistence.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.time.Instant;
import java.util.UUID;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static com.telxira.smsportal.meta.core.model.MessageDirection.OUTGOING;
import static com.telxira.smsportal.meta.expose.StatusType.NEW;
import static java.util.UUID.randomUUID;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureTestDatabase(replace = NONE)
@AutoConfigureWireMock(port = 0)
@AutoConfigureWebTestClient
@Import({
        MockedRabbitMqConfig.class,
        MockedAuditingEntityListenerConfig.class
})
class MediaControllerTest {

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
    private MetaPhoneNumberEntityRepository metaPhoneNumberEntityRepository;

    @Value("${wiremock.server.port}")
    private int wireMockPort;

    @AfterEach
    void tearDown() {
        messageRepository.deleteAll();
        targetRepository.deleteAll();
        accountRepository.deleteAll();
        tenantRepository.deleteAll();
    }

    @Test
    void getMediaHeaders() {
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
                        .source("3142592999")
                        .externalId(randomUUID())
                        .phoneNumber("fake")
                        .name("name")

        );
        var target = targetRepository.save(
                new MetaTarget()
                        .phoneNumber(phoneNumber)
                        .externalId(randomUUID())
                        .metaDestination(new MetaDestination().destination("+1 000 000 000"))
        );

        String messageExternalId = "00000000-1111-0000-0000-000000000000";
        String filenameWithExtension = "dummy45.pdf";
        createMessage(target, filenameWithExtension, messageExternalId);

        configureFor("localhost", wireMockPort);
        stubFor(head(urlEqualTo("/bucket/" + filenameWithExtension))
                .willReturn(aResponse()
                                .withStatus(200)
                                .withHeader("Content-Type", "application/pdf")
                                .withHeader("Content-Length", "4000212")
                                .withHeader("Content-Disposition",
                                        "attachment; filename=\"" + filenameWithExtension + "\"")));

        webClient.head()
                .uri("/api/media/{messageExternalId}", messageExternalId)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_PDF_VALUE)
                .expectHeader().valueEquals(HttpHeaders.CONTENT_LENGTH, "4000212")
                .expectHeader().valueEquals(HttpHeaders.CONTENT_DISPOSITION,
                                        "attachment; filename=\"" + filenameWithExtension + "\"");

        verify(1, headRequestedFor(urlEqualTo("/bucket/" + filenameWithExtension)));
    }

    @Test
    void getHeadersForNonExistingMedia() {
        String nonExistingMessageExternalId = "c7fedbdc-4f1c-4556-8dd2-3d60b7356f66";

        webClient.head()
                .uri("/api/media/{messageExternalId}", nonExistingMessageExternalId)
                .exchange()
                .expectStatus().isNotFound();
    }

    public void createMessage(MetaTarget target, String filenameWithExtension, String externalId) {
        messageRepository.save(
            new MetaDocumentMessage(filenameWithExtension)
                .link("http://localhost:8999/api/media/" + externalId)
                .originUrl("http://localhost:" + wireMockPort + "/bucket/" + filenameWithExtension)
                .externalId(UUID.fromString(externalId))
                .target(target)
                .direction(OUTGOING)
                .metaMessageId("wamid.1")
                .recentStatus(NEW)
                .createdAt(Instant.parse("2024-05-07T11:41:55.072413Z"))
        );
    }
}
