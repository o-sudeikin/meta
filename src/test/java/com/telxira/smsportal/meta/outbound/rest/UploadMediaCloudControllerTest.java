package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.meta.authorization.core.domain.Role;
import com.telxira.smsportal.meta.core.usecase.UploadFileToMetaCloudUseCase;
import com.telxira.smsportal.common.security.AuthenticatedUserClaims;
import com.telxira.smsportal.common.security.JwtClaimsExtractor;
import com.telxira.smsportal.common.security.SecurityValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.reactive.ReactiveSecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.BodyInserters;
import reactor.core.publisher.Mono;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;


@WebFluxTest(
        controllers = UploadMediaCloudController.class,
        excludeAutoConfiguration = ReactiveSecurityAutoConfiguration.class)
@AutoConfigureWebTestClient
class UploadMediaCloudControllerTest {

    @Autowired
    private WebTestClient webClient;

    @MockBean
    private UploadFileToMetaCloudUseCase uploadFileToMetaCloudUseCase;

    @MockBean
    private JwtClaimsExtractor jwtClaimsExtractor;

    @MockBean
    private SecurityValidator metaAccountSecurityValidator;

    private MockMultipartFile jpegFile;
    private MockMultipartFile pdfFile;

    @BeforeEach
    void setUp() {
        jpegFile = new MockMultipartFile(
                "file",
                "test-image.jpeg",
                MediaType.IMAGE_JPEG_VALUE,
                "test image content jpeg".getBytes()
        );

        pdfFile = new MockMultipartFile(
                "file",
                "test-image.png",
                MediaType.APPLICATION_PDF_VALUE,
                "test image content png".getBytes()
        );
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldReturnFileId() {
        String businessAccountId = "34574b02-df0a-4629-a523-30c20808ac94";
        AuthenticatedUserClaims claims = new AuthenticatedUserClaims(Role.ROLE_USER, "appId", UUID.randomUUID().toString());

        when(jwtClaimsExtractor.extractClaims()).thenReturn(Mono.just(claims));
        when(metaAccountSecurityValidator.isAuthorizedForBusinessAccountUser(claims, businessAccountId)).thenReturn(Mono.just(Boolean.TRUE));
        when(uploadFileToMetaCloudUseCase.uploadFiles(any(Mono.class), any(Long.class), any(String.class))).thenReturn(Mono.just("1234"));

        webClient.post()
                .uri("/api/34574b02-df0a-4629-a523-30c20808ac94/upload/media")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .header("Content-Length", "355000")
                .body(BodyInserters.fromMultipartData("filePart", jpegFile))
                .exchange().expectStatus().isOk()
                .expectBody().json(
                        """
                                         {fileId : '1234'}
                                """);
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldRefuseFile() {
        webClient.post()
                .uri("/api/1234/upload/media")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData("filePart", pdfFile))
                .exchange().expectStatus().is5xxServerError();
    }
}