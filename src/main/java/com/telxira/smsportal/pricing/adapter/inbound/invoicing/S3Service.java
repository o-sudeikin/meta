package com.telxira.smsportal.pricing.adapter.inbound.invoicing;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.auth.signer.AwsS3V4Signer;
import software.amazon.awssdk.core.async.AsyncRequestBody;
import software.amazon.awssdk.core.async.AsyncResponseTransformer;
import software.amazon.awssdk.core.client.config.ClientOverrideConfiguration;
import software.amazon.awssdk.core.client.config.SdkAdvancedClientOption;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3AsyncClient;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.net.URI;
import java.nio.ByteBuffer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import static com.telxira.smsportal.pricing.adapter.inbound.invoicing.InvoiceConstants.*;

@Slf4j
@Service
public class S3Service {

    private final String bucketName;
    private final S3AsyncClient s3Client;

    public S3Service(@Value("${premise.aws.region}") String region,
                     @Value("${premise.aws.endpoint}") String endpoint,
                     @Value("${premise.aws.credentials.accessKey}") String accessKey,
                     @Value("${premise.aws.credentials.secretKey}") String secretKey,
                     @Value("${attachments.s3.bucket}") String bucketName) {
        this.bucketName = bucketName;
        this.s3Client = S3AsyncClient.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)))
                .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build())
                .overrideConfiguration(ClientOverrideConfiguration.builder()
                        .putAdvancedOption(SdkAdvancedClientOption.SIGNER, AwsS3V4Signer.create())
                        .build())
                .build();
    }

    public String generateKey(String businessAccountId, String extension) {
        LocalDateTime now = LocalDateTime.now();
        return String.format("%s/%s/%d/%s%s", PREFIX, businessAccountId, now.getYear(),
                now.format(DateTimeFormatter.ofPattern("yyyy-MM-ddHHmmss")), extension);
    }

    public Mono<Boolean> uploadInvoicesPairFiles(String id, String pdfKey, String excelKey,
                                                Flux<ByteBuffer> pdfContent, Flux<ByteBuffer> excelContent) {
        LocalDateTime now = LocalDateTime.now();

        Map<String, String> pdfMetadata = new HashMap<>();
        pdfMetadata.put("id", id);
        pdfMetadata.put("document-type", "pdf");
        pdfMetadata.put("related-document", excelKey);
        pdfMetadata.put("creation-date", now.toString());

        Map<String, String> excelMetadata = new HashMap<>();
        excelMetadata.put("id", id);
        excelMetadata.put("document-type", "xlsx");
        excelMetadata.put("related-document", pdfKey);
        excelMetadata.put("creation-date", now.toString());
        return uploadFile(pdfContent, PDF_CONTENT_TYPE, pdfKey, pdfMetadata)
                .flatMap(pdfUploaded ->
                        uploadFile(excelContent, EXCEL_CONTENT_TYPE, excelKey, excelMetadata)
                                .map(excelUploaded -> {
                                    log.info("Successfully uploaded invoice pair with ID {}", id);
                                    return true;
                                }))
                .onErrorResume(e -> {
                    log.error("Failed to upload invoice pair with ID {}: {}", id, e.getMessage());
                    return Mono.error(new RuntimeException("Failed to upload invoice pair", e));
                });
    }

    public Mono<ResponseEntity<Flux<ByteBuffer>>> downloadInvoice(String key) {
        return Mono.fromFuture(s3Client.getObject(GetObjectRequest.builder().bucket(bucketName).key(key).build(), AsyncResponseTransformer.toPublisher())).
                map(response -> {
                    String contentType = response.response().contentType() != null ?
                            response.response().contentType() : MediaType.APPLICATION_OCTET_STREAM_VALUE;
                    long contentLength = response.response().contentLength();
                    String contentDisposition = response.response().contentDisposition();
                    return ResponseEntity.ok()
                            .header(HttpHeaders.CONTENT_TYPE, contentType)
                            .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(contentLength))
                            .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition)
                            .body(Flux.from(response)
                                    .subscribeOn(Schedulers.boundedElastic()));
                });
    }

    private Mono<Boolean> uploadFile(Flux<ByteBuffer> content, String contentType,
                                     String key, Map<String, String> metadata) {
        return content.collectList()
                .flatMap(buffers -> {
                    int size = buffers.stream().mapToInt(ByteBuffer::remaining).sum();
                    ByteBuffer combined = ByteBuffer.allocate(size);
                    buffers.forEach(combined::put);
                    combined.flip();
                    return Mono.fromFuture(s3Client.putObject(PutObjectRequest.builder()
                                    .bucket(bucketName)
                                    .key(key)
                                    .contentType(contentType)
                                    .metadata(metadata)
                                    .build(), AsyncRequestBody.fromByteBuffer(combined)))
                            .map(response -> true);
                }).onErrorResume(e -> {
                    log.error("Failed to upload file {}: {}", key, e.getMessage());
                    return Mono.just(false);
                });
    }

}

