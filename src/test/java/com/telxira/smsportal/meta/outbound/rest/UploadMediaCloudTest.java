package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.meta.MockedAuditingEntityListenerConfig;
import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.authorization.BackendTokenGenerator;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaTenant;
import com.telxira.smsportal.meta.core.usecase.MediaFileWhatsappUploadUseCase;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.FileUploadClient;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.WhatsAppClient;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMediaFile;
import com.telxira.smsportal.meta.outbound.persistence.MetaAccountEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaTenantEntityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.BodyInserters;
import reactor.core.publisher.Mono;

import java.util.UUID;

import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;

@SpringBootTest
@AutoConfigureWebTestClient
@AutoConfigureTestDatabase(replace = NONE)
@Import({
        MockedRabbitMqConfig.class,
        MockedAuditingEntityListenerConfig.class
})
@DirtiesContext
class UploadMediaCloudTest {

    @Autowired
    private WebTestClient webClient;

    @Autowired
    private MetaTenantEntityRepository tenantRepository;

    @Autowired
    private MetaAccountEntityRepository accountRepository;

    @MockBean
    private WhatsAppClient whatsAppClient;

    @MockBean
    private FileUploadClient fileUploadClient;

    @MockBean
    private MediaFileWhatsappUploadUseCase mediaFileWhatsappUploadUseCase;

    private MockMultipartFile jpegFile;

    @BeforeEach
    void setUp() {
        jpegFile = new MockMultipartFile(
                "file",
                "test-image.jpeg",
                MediaType.IMAGE_JPEG_VALUE,
                "test image content jpeg".getBytes()
        );
    }

    @Test
    void shouldFindMetaAppIdAndReturnFileId() {

        //given
        String customerUuid = "c31011a4-f6d7-45f7-8c5d-32ff76f309e2";
        var tenant = tenantRepository.save(new MetaTenant().setExternalId(UUID.fromString(customerUuid)));
        accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(WHATSAPP)
                        .businessAccountId("ba.id")
                        .accessToken("TheAcCeSsToKen")
                        .externalId(UUID.fromString(customerUuid))
                        .metaAppId("123321")
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );
        String jwtToken = BackendTokenGenerator.createUserTokenWithAppId("userName", "appId", customerUuid);
        WhatsAppMediaFile.CreateSession.Response response = new WhatsAppMediaFile.CreateSession.Response("666");

        //when
        when(whatsAppClient.createSession(any(WhatsAppMediaFile.CreateSession.Request.class))).thenReturn(Mono.just(response));
        when(mediaFileWhatsappUploadUseCase.upload(ArgumentMatchers.any(), any(MetaAccount.class), ArgumentMatchers.any())).thenReturn(Mono.just("nasz_piekny_file_id"));

        webClient.post()
                .uri("/api/ba.id/upload/media")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .header("Content-Length", "355000")
                .header("Authorization", "Bearer " + jwtToken)
                .body(BodyInserters.fromMultipartData("filePart", jpegFile))
                .exchange().expectStatus().isOk()
                .expectBody().json(
                        """
                                         {fileId : 'nasz_piekny_file_id'}
                                """);


    }

    @Test
    void shouldNotFindMetaAppIdWrongExternalAccountId() {

        //given
        var tenant = tenantRepository.save(new MetaTenant().setExternalId(UUID.fromString("c31011a4-f6d7-45f7-8c5d-32ff76f309e3")));
        accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(WHATSAPP)
                        .businessAccountId("c31011a4-f6d7-45f7-8c5d-32ff76f309e3")
                        .accessToken("TheAcCeSsToKen")
                        .externalId(UUID.fromString("c31011a4-f6d7-45f7-8c5d-32ff76f309e3"))
                        .metaAppId("123321")
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );
        String jwtToken = BackendTokenGenerator.createUserTokenWithAppId("userName", "appId", "c31011a4-f6d7-45f7-8c5d-32ff76f309e3");

        WhatsAppMediaFile.CreateSession.Response response = new WhatsAppMediaFile.CreateSession.Response("666");
        WhatsAppMediaFile.UploadFile.Response responseUpload = new WhatsAppMediaFile.UploadFile.Response("nasz_piekny_file_id");
        //when
        when(whatsAppClient.createSession(any(WhatsAppMediaFile.CreateSession.Request.class))).thenReturn(Mono.just(response));
        when(fileUploadClient.uploadFile(any(WhatsAppMediaFile.UploadFile.Request.class))).thenReturn(Mono.just(responseUpload));


        webClient.post()
                .uri("/api/c31011a4-f6d7-45f7-8c5d-32ff76f309e1/upload/media")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .header("Content-Length", "355000")
                .header("Authorization", "Bearer " + jwtToken)
                .body(BodyInserters.fromMultipartData("filePart", jpegFile))
                .exchange().expectStatus().isForbidden();

    }

    @Test
    void shouldNotFindMetaAppIdCustomerUUIDNotMatchAccount() {

        //given
        var tenant = tenantRepository.save(new MetaTenant().setExternalId(UUID.fromString("c31011a4-f6d7-45f7-8c5d-32ff76f309e4")));
        accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(WHATSAPP)
                        .businessAccountId("ba.id3")
                        .accessToken("TheAcCeSsToKen")
                        .metaAppId("123321")
                        .externalId(UUID.randomUUID())
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );
        String jwtToken = BackendTokenGenerator.createUserTokenWithAppId("userName", "appId", "931011a4-f6d7-45f7-8c5d-32ff76f309e4");

        WhatsAppMediaFile.CreateSession.Response response = new WhatsAppMediaFile.CreateSession.Response("666");
        WhatsAppMediaFile.UploadFile.Response responseUpload = new WhatsAppMediaFile.UploadFile.Response("nasz_piekny_file_id");
        //when
        when(whatsAppClient.createSession(any(WhatsAppMediaFile.CreateSession.Request.class))).thenReturn(Mono.just(response));
        when(fileUploadClient.uploadFile(any(WhatsAppMediaFile.UploadFile.Request.class))).thenReturn(Mono.just(responseUpload));


        webClient.post()
                .uri("/api/f7afae06-b4f6-4449-bf0e-668d177838c2/upload/media")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .header("Content-Length", "355000")
                .header("Authorization", "Bearer " + jwtToken)
                .body(BodyInserters.fromMultipartData("filePart", jpegFile))
                .exchange().expectStatus().isForbidden();

    }

}