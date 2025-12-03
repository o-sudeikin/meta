package com.telxira.smsportal.pricing.adapter.inbound.invoicing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import software.amazon.awssdk.core.async.AsyncRequestBody;
import software.amazon.awssdk.core.async.AsyncResponseTransformer;
import software.amazon.awssdk.services.s3.S3AsyncClient;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.nio.ByteBuffer;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class S3ServiceTest {

    @Mock
    private S3AsyncClient s3Client;

    private S3Service s3Service;

    private final String bucketName = "test-bucket";
    private final String region = "us-east-1";
    private final String endpoint = "https://s3.amazonaws.com";
    private final String accessKey = "test-access-key";
    private final String secretKey = "test-secret-key";

    @BeforeEach
    void setUp() {
        s3Service = new S3Service(region, endpoint, accessKey, secretKey, bucketName);
        ReflectionTestUtils.setField(s3Service, "s3Client", s3Client);
    }

    @Test
    void uploadInvoicesPairFilesShouldUploadBothFiles() {
        String id = "test-id";
        String pdfKey = "test.pdf";
        String excelKey = "test.xlsx";
        Flux<ByteBuffer> pdfContent = Flux.just(ByteBuffer.wrap("pdf content".getBytes()));
        Flux<ByteBuffer> excelContent = Flux.just(ByteBuffer.wrap("excel content".getBytes()));

        PutObjectResponse putObjectResponse = PutObjectResponse.builder().build();
        when(s3Client.putObject(any(PutObjectRequest.class), any(AsyncRequestBody.class)))
                .thenReturn(CompletableFuture.completedFuture(putObjectResponse));

        Mono<Boolean> result = s3Service.uploadInvoicesPairFiles(id, pdfKey, excelKey,
                pdfContent, excelContent);
        StepVerifier.create(result).expectNextCount(1).verifyComplete();

        ArgumentCaptor<PutObjectRequest> requestCaptor = ArgumentCaptor.forClass(PutObjectRequest.class);
        verify(s3Client, times(2)).putObject(requestCaptor.capture(), any(AsyncRequestBody.class));

        var requests = requestCaptor.getAllValues();
        assertThat(requests).hasSize(2);
        assertThat(requests.get(0).key()).isEqualTo(pdfKey);
        assertThat(requests.get(0).contentType()).isEqualTo("application/pdf");
        assertThat(requests.get(1).key()).isEqualTo(excelKey);
        assertThat(requests.get(1).contentType()).isEqualTo("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    }

    @Test
    void downloadInvoiceShouldHandleS3Exception() {
        String key = "non-existent-file.pdf";

        CompletableFuture<byte[]> failedFuture = new CompletableFuture<>();
        failedFuture.completeExceptionally(S3Exception.builder().statusCode(404).message("Not Found").build());

        when(s3Client.getObject(any(GetObjectRequest.class), any(AsyncResponseTransformer.class))).thenReturn(failedFuture);

        Mono<ResponseEntity<Flux<ByteBuffer>>> result = s3Service.downloadInvoice(key);
        StepVerifier.create(result).expectError(S3Exception.class).verify();
    }

    @Test
    void generateKeyShouldHandleSpecialCharactersInCustomerName() {
        String customerName = "Test Company & Co., Ltd.";
        String extension = ".pdf";
        String result = s3Service.generateKey(customerName, extension);
        assertThat(result).contains("Test Company & Co., Ltd./2025/");
    }
}
