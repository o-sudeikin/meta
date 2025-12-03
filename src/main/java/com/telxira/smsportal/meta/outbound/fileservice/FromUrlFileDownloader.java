package com.telxira.smsportal.meta.outbound.fileservice;

import com.telxira.smsportal.meta.core.cache.FileMetadataCacheService;
import com.telxira.smsportal.meta.outbound.fileservice.FileResource.MetadataBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.net.MalformedURLException;
import java.net.URL;
import java.nio.ByteBuffer;
import java.util.Map;

import static org.springframework.http.ContentDisposition.attachment;

@Slf4j
public class FromUrlFileDownloader implements RemoteFileDownloader {

    public static final int MEM_BUFFER_SIZE = 1024 * 1024 * 100;

    private final WebClient webClient;
    private final FileMetadataCacheService fileMetadataCacheService;

    public FromUrlFileDownloader(WebClient.Builder webClientBuilder, FileMetadataCacheService fileMetadataCacheService) {
        this.webClient = webClientBuilder
                .exchangeStrategies(
                        ExchangeStrategies.builder()
                                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(MEM_BUFFER_SIZE))
                                .build()
                )
                .build();
        this.fileMetadataCacheService = fileMetadataCacheService;
    }

    @Override
    public Mono<FileResource> downloadFile(String url) {
        return webClient.get()
                .uri(url)
                .retrieve()
                .toEntityFlux(ByteBuffer.class)
                .map(entity -> {
                    HttpHeaders headers = entity.getHeaders();
                    String contentType = headers.getContentType() != null ?
                            headers.getContentType().toString() : MediaType.APPLICATION_OCTET_STREAM_VALUE;

                    Map<String, String> fileMetadata =
                        new MetadataBuilder()
                            .withContentType(contentType)
                            .withContentLength(headers.getContentLength())
                            .withContentDisposition(attachment().filename(headers.getContentDisposition().getFilename()).build().toString())
                            .build();

                    fileMetadataCacheService.addMetadata(url, fileMetadata);
                    return new FileResource(fileMetadata, entity.getBody());
                });
    }

    @Override
    public Mono<Map<String, String>> getFileMetadata(String url) {
        try {
            return getFileMetadata(new URL(url));
        } catch (MalformedURLException e) {
            log.error("Invalid url: {}", url, e);
            return Mono.empty();
        }
    }

    @Override
    public Mono<Map<String, String>> getFileMetadata(URL address) {
        String url = address.toString();
        Map<String, String> cachedFileMetadata = fileMetadataCacheService.getMetadata(url);
        if (cachedFileMetadata != null) {
            return Mono.just(cachedFileMetadata);
        }

        log.info("Getting file metadata by calling HTTP HEAD for {}", address);
        return webClient.head().uri(url).exchangeToMono(ClientResponse::toBodilessEntity)
                .handle((entity, sink) -> {
                            if (entity.getStatusCode().isError()) {
                                String errorMessage = String.format("Request to URL %s failed with status code: %d", url, entity.getStatusCode().value());
                                sink.error(new FileServiceException(errorMessage));
                                return;
                            }

                            HttpHeaders headers = entity.getHeaders();
                            String contentType = headers.getContentType() != null ?
                                    headers.getContentType().toString() : MediaType.APPLICATION_OCTET_STREAM_VALUE;

                            Map<String, String> fileMetadata =
                                new FileResource.MetadataBuilder()
                                    .withContentType(contentType)
                                    .withContentLength(headers.getContentLength())
                                    .withContentDisposition(attachment().filename(headers.getContentDisposition().getFilename()).build().toString())
                                    .build();

                            fileMetadataCacheService.addMetadata(url, fileMetadata);
                            sink.next(fileMetadata);
                        }
                );
    }

}
