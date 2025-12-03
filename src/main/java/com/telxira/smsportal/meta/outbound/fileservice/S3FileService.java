package com.telxira.smsportal.meta.outbound.fileservice;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.core.async.AsyncRequestBody;
import software.amazon.awssdk.core.async.AsyncResponseTransformer;
import software.amazon.awssdk.http.SdkHttpResponse;
import software.amazon.awssdk.services.s3.S3AsyncClient;
import software.amazon.awssdk.services.s3.model.*;

import java.nio.ByteBuffer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import static org.springframework.http.ContentDisposition.attachment;

@Slf4j
@RequiredArgsConstructor
public class S3FileService implements FileService {

    public static final String ORIGINAL_NAME = "Original-Name";

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private static final Map<String, String> CONTENT_TYPE_TO_EXTENSION_MAP = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/gif", "gif",
            "video/mp4", "mp4",
            "video/mpeg", "mpeg",
            "application/pdf", "pdf",
            "application/msword", "doc",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "docx"
    );

    private static final Set<String> DOCUMENT_CONTENT_TYPES = Set.of(
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );

    private final S3AsyncClient amazonS3;
    private final String storageUrl;
    private final String bucketName;

    @Override
    public Mono<String> uploadFile(Flux<ByteBuffer> file, String mimeType, String filename) {
        return file.collectList().flatMap(a -> {
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(filename)
                    .contentType(mimeType)
                    .build();

            ByteBuffer[] array = a.toArray(ByteBuffer[]::new);

            AsyncRequestBody body = AsyncRequestBody.fromRemainingByteBuffers(array);
            return uploadFile(request, body);
        });
    }

    private Mono<String> uploadFile(PutObjectRequest request, AsyncRequestBody body) {
        CompletableFuture<String> futureResponse = amazonS3.putObject(request, body).thenApply(response -> request.key());

        return Mono.fromFuture(() -> futureResponse.thenApply(_unused -> request.key()))
                .handle((uploadFilename, sink) -> {
                    log.info("The upload file name: {}", uploadFilename);
                    String s3fileUrl = buildInternalLink(request.key());
                    log.info("Generated URL for getting file from file service: {}", s3fileUrl);
                    sink.next(s3fileUrl);
                });
    }

    @Override
    public Mono<Boolean> deleteFile(String filename) {
        return Mono.fromFuture(
                amazonS3.deleteObject(
                        DeleteObjectRequest.builder()
                                .bucket(bucketName)
                                .key(filename)
                                .build()
                ).thenApply(response -> true)
        ).handle((deleted, sink) -> sink.next(deleted));
    }

    @Override
    public Mono<FileResource> downloadFile(String objectKey) {
        return Mono.fromFuture(amazonS3.getObject(GetObjectRequest.builder().bucket(bucketName).key(objectKey).build(), AsyncResponseTransformer.toPublisher())).
                map(response -> {
                    checkResult(response.response());

                    return new FileResource(
                            new FileResource.MetadataBuilder()
                                    .withFilename(getMetadataItem(response.response(), "filename", objectKey))
                                    .withOriginalName(getMetadataItem(response.response(), ORIGINAL_NAME, ""))
                                    .withContentLength(response.response().contentLength())
                                    .withContentType(response.response().contentType())
                                    .build(),
                            Flux.from(response)
                    );
                });
    }

    @Override
    public Mono<Map<String, String>> getFileMetadata(String objectKey) {
        return Mono.fromFuture(amazonS3.headObject(builder -> builder.bucket(bucketName).key(objectKey).build()))
                .map(response -> {
                    checkResult(response);

                    String contentType = response.contentType();
                    String customFileName = generateFileNameBasedOnType(contentType, objectKey);

                    return new FileResource.MetadataBuilder()
                            .withContentLength(response.contentLength())
                            .withContentType(contentType)
                            .withContentDisposition(attachment().filename(customFileName).build().toString())
                            .build();
                })
                .onErrorResume(e -> Mono.empty());
    }

    private String generateFileNameBasedOnType(String contentType, String objectKey) {
        LocalDateTime now = LocalDateTime.now();

        String timestamp = now.format(DATE_FORMATTER);
        String extension = getFileExtension(contentType);

        if (contentType.startsWith("image/")) {
            return "Whatsapp_Image_" + timestamp + "." + extension;
        } else if (contentType.startsWith("video/")) {
            return "Whatsapp_Video_" + timestamp + "." + extension;
        } else if (isDocument(contentType)) {
            return "Whatsapp_Document_" + timestamp + "." + extension;
        } else {
            return objectKey;
        }
    }

    private String getFileExtension(String contentType) {
        return CONTENT_TYPE_TO_EXTENSION_MAP.getOrDefault(contentType, "");
    }

    private boolean isDocument(String contentType) {
        return DOCUMENT_CONTENT_TYPES.contains(contentType);
    }

    private String getMetadataItem(GetObjectResponse sdkResponse, String key, String defaultValue) {
        for (Map.Entry<String, String> entry : sdkResponse.metadata()
                .entrySet()) {
            if (entry.getKey()
                    .equalsIgnoreCase(key)) {
                return entry.getValue();
            }
        }
        return defaultValue;
    }

    private String buildInternalLink(String filename) {
        return storageUrl + "/" + bucketName + "/" + filename;
    }

    private static void checkResult(S3Response response) {
        SdkHttpResponse sdkResponse = response.sdkHttpResponse();
        if (sdkResponse != null && sdkResponse.isSuccessful()) {
            return;
        }
        throw new FileServiceException("Error while getting the SDK response" + sdkResponse);
    }
}
