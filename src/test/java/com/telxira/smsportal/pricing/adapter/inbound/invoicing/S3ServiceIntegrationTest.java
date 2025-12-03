package com.telxira.smsportal.pricing.adapter.inbound.invoicing;

import com.telxira.smsportal.meta.MinIoTestContainer;
import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MinIOContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import software.amazon.awssdk.services.s3.S3AsyncClient;
import software.amazon.awssdk.services.s3.model.BucketAlreadyOwnedByYouException;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.ExecutionException;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
@Import(MockedRabbitMqConfig.class)
class S3ServiceIntegrationTest {

    @Container
    private static final MinIOContainer minIo = MinIoTestContainer.createMinIo()
            .withUserName("access_key")
            .withPassword("secret_key");

    @Autowired
    private S3Service s3Service;

    @Autowired
    private S3AsyncClient s3Client;

    private static final String bucketName = "whatsapp-attachments";

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("premise.aws.endpoint", minIo::getS3URL);
        registry.add("premise.aws.region", () -> "eu-central-1");
        registry.add("premise.aws.credentials.accessKey", () -> "access_key");
        registry.add("premise.aws.credentials.secretKey", () -> "secret_key");
        registry.add("attachments.s3.bucket", () -> bucketName);
        MinIoTestContainer.registerProperties(registry, minIo);
    }

    @BeforeEach
    void setUp() throws InterruptedException {
        CreateBucketRequest createBucketRequest = CreateBucketRequest.builder()
                .bucket(bucketName)
                .build();
        try {
            s3Client.createBucket(createBucketRequest).get();
        } catch (ExecutionException e) {
            if (!(e.getCause() instanceof BucketAlreadyOwnedByYouException)) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    void downloadInvoiceShouldReturnPdfFileWithCorrectHeaders() {
        String customerName = "Test Customer PDF";
        String pdfContent = "This is a PDF file content for testing download functionality";

        Flux<ByteBuffer> pdfFlux = Flux.just(ByteBuffer.wrap(pdfContent.getBytes(StandardCharsets.UTF_8)));
        String pdfKey = s3Service.generateKey(customerName, ".pdf");

        s3Service.uploadInvoicesPairFiles("test-invoice-pdf", pdfKey, "dummy-excel.xlsx",
                pdfFlux, Flux.just(ByteBuffer.wrap("dummy".getBytes()))).block(Duration.ofSeconds(10));

        Mono<ResponseEntity<Flux<ByteBuffer>>> downloadResult = s3Service.downloadInvoice(pdfKey);

        StepVerifier.create(downloadResult)
                .assertNext(response -> {
                    assertThat(response.getStatusCode().value()).isEqualTo(200);

                    assertThat(response.getHeaders().getFirst(HttpHeaders.CONTENT_TYPE))
                            .isEqualTo("application/pdf");

                    StepVerifier.create(response.getBody())
                            .expectNextMatches(buffer -> {
                                byte[] bytes = new byte[buffer.remaining()];
                                buffer.get(bytes);
                                String content = new String(bytes, StandardCharsets.UTF_8);
                                return pdfContent.equals(content);
                            })
                            .verifyComplete();
                })
                .verifyComplete();
    }

    @Test
    void downloadInvoiceShouldReturnExcelFileWithCorrectHeaders() {
        String customerName = "Test Customer Excel";
        String excelContent = "This is Excel file content with some spreadsheet data";

        Flux<ByteBuffer> excelFlux = Flux.just(ByteBuffer.wrap(excelContent.getBytes(StandardCharsets.UTF_8)));
        String excelKey = s3Service.generateKey(customerName, ".xlsx");
        s3Service.uploadInvoicesPairFiles("test-invoice-excel", "dummy-pdf.pdf", excelKey,
                Flux.just(ByteBuffer.wrap("dummy".getBytes())), excelFlux).block(Duration.ofSeconds(10));
        Mono<ResponseEntity<Flux<ByteBuffer>>> downloadResult = s3Service.downloadInvoice(excelKey);

        StepVerifier.create(downloadResult)
                .assertNext(response -> {
                    assertThat(response.getStatusCode().value()).isEqualTo(200);
                    String actualContentType = response.getHeaders().getFirst(HttpHeaders.CONTENT_TYPE);

                    assertThat(actualContentType).isNotNull();
                    assertThat(actualContentType).isEqualTo("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

                    StepVerifier.create(response.getBody())
                            .expectNextMatches(buffer -> {
                                byte[] bytes = new byte[buffer.remaining()];
                                buffer.get(bytes);
                                String content = new String(bytes, StandardCharsets.UTF_8);
                                return excelContent.equals(content);
                            })
                            .verifyComplete();
                })
                .verifyComplete();
    }

    @Test
    void downloadInvoiceShouldHandleLargeFile() {
        String customerName = "Large File Customer";
        StringBuilder largeContentBuilder = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            largeContentBuilder.append("This is line number ").append(i)
                    .append(" with some additional content to make the file larger.\n");
        }
        String largeContent = largeContentBuilder.toString();

        Flux<ByteBuffer> largeFileFlux = Flux.just(ByteBuffer.wrap(largeContent.getBytes(StandardCharsets.UTF_8)));
        String largeFileKey = s3Service.generateKey(customerName, ".pdf");

        s3Service.uploadInvoicesPairFiles("large-file-test", largeFileKey, "dummy.xlsx",
                        largeFileFlux, Flux.just(ByteBuffer.wrap("small".getBytes())))
                .block(Duration.ofSeconds(30));

        Mono<ResponseEntity<Flux<ByteBuffer>>> downloadResult = s3Service.downloadInvoice(largeFileKey);

        StepVerifier.create(downloadResult)
                .assertNext(response -> {
                    assertThat(response.getStatusCode().value()).isEqualTo(200);

                    StepVerifier.create(
                                    response.getBody()
                                            .reduce(ByteBuffer.allocate(0), (acc, buffer) -> {
                                                ByteBuffer combined = ByteBuffer.allocate(acc.remaining() + buffer.remaining());
                                                combined.put(acc);
                                                combined.put(buffer);
                                                combined.flip();
                                                return combined;
                                            })
                            )
                            .expectNextMatches(combinedBuffer -> {
                                byte[] bytes = new byte[combinedBuffer.remaining()];
                                combinedBuffer.get(bytes);
                                String downloadedContent = new String(bytes, StandardCharsets.UTF_8);
                                return largeContent.equals(downloadedContent);
                            })
                            .verifyComplete();
                })
                .verifyComplete();
    }

    @Test
    void downloadInvoiceShouldReturnErrorForNonExistentFile() {
        String nonExistentKey = "non-existent-file-" + System.currentTimeMillis() + ".pdf";
        Mono<ResponseEntity<Flux<ByteBuffer>>> downloadResult = s3Service.downloadInvoice(nonExistentKey);
        StepVerifier.create(downloadResult)
                .expectError()
                .verify();
    }

}