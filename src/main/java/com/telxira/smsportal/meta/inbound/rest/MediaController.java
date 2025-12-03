package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.core.model.message.typed.*;
import com.telxira.smsportal.meta.core.require.MetaMessageRepository;
import com.telxira.smsportal.meta.outbound.fileservice.FileService;
import com.telxira.smsportal.meta.outbound.fileservice.RemoteFileDownloader;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.nio.ByteBuffer;
import java.util.UUID;

import static feign.Util.isNotBlank;
import static org.apache.commons.collections4.CollectionUtils.emptyIfNull;
import static org.springframework.http.ContentDisposition.attachment;
import static org.springframework.http.ContentDisposition.inline;
import static org.springframework.http.ResponseEntity.notFound;

@Slf4j
@RequestMapping("/api/media/{messageExternalId}")
@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
class MediaController {

    private final MetaMessageRepository messageRepository;
    private final RemoteFileDownloader fileDownloader;
    private final FileService fileService;

    @Operation(summary = "Retrieve message attachments")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Success",
                    content = {
                            @Content(mediaType = "*/*", schema = @Schema(type = "string", format = "binary"))
                    }
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Message attachments not found",
                    content = @Content
            )
    })
    @GetMapping
    public Mono<ResponseEntity<Flux<ByteBuffer>>> getMedia(
            @Parameter(example = "00000000-0000-0000-0000-000000000000")
            @PathVariable UUID messageExternalId) {
        log.info("HTTP GET for {} message external id called", messageExternalId);
        var message = messageRepository.findByExternalId(messageExternalId);
        if (message.isPresent()) {
            var foundMessage = message.get();
            if (foundMessage instanceof MetaMediaMessage media) {
                if (foundMessage.isIncomingMessage()) {
                    return downloadIncomingFile(messageExternalId);
                }
                String filename = media instanceof MetaDocumentMessage
                        ? ((MetaDocumentMessage) media).filename()
                        : null;
                String originUrl = media.originUrl();
                if (isNotBlank(originUrl)) {
                    return downloadFile(originUrl, filename);
                }
            } else if (foundMessage instanceof MetaTemplateMessage template) {
                MediaAttachment mediaAttachment = template.attachments().stream().findFirst().orElseThrow(() -> new IllegalArgumentException("Message does not contain any media"));
                return downloadFile(mediaAttachment.originUrl(), mediaAttachment.title());
            } else {
                log.warn("Message {} does not contain media", messageExternalId);
            }
        } else {
            log.error("Cannot find message for given ID: {}", messageExternalId);
        }
        return Mono.just(notFound().build());
    }

    @Operation(summary = "Retrieve headers for message attachments",
               description = "Fetches HTTP headers for a specific media message without downloading the content. Useful for determining file size, type, and disposition/filename before a full download.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Success - Headers found for the message"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Not Found - No headers available for the given message ID"
            )
    })
    @RequestMapping(method = RequestMethod.HEAD)
    public Mono<ResponseEntity<Void>> getMediaHeaders(
            @Parameter(example = "00000000-0000-0000-0000-000000000000")
            @PathVariable UUID messageExternalId) {
        log.info("HTTP HEAD for {} message external id called", messageExternalId);
        var message = messageRepository.findByExternalId(messageExternalId);
        if (message.isPresent()) {
            var foundMessage = message.get();
            if (foundMessage instanceof MetaMediaMessage media) {
                if (foundMessage.isIncomingMessage()) {
                    return fileService.getFileMetadata(messageExternalId.toString())
                            .map(headersMap -> {
                                HttpHeaders httpHeaders = new HttpHeaders();
                                headersMap.forEach(httpHeaders::add);
                                return new ResponseEntity<Void>(null, httpHeaders, HttpStatus.OK);
                            })
                            .switchIfEmpty(Mono.just(ResponseEntity.notFound().build()));
                }
                return fileDownloader.getFileMetadata(media.originUrl())
                        .map(headersMap -> {
                            HttpHeaders httpHeaders = new HttpHeaders();
                            headersMap.forEach(httpHeaders::add);
                            return new ResponseEntity<Void>(null, httpHeaders, HttpStatus.OK);
                        })
                        .switchIfEmpty(Mono.just(ResponseEntity.notFound().build()));
            } else {
                log.warn("Message {} does not contain media", messageExternalId);
            }
        } else {
            log.error("Cannot find message for given ID: {}", messageExternalId);
        }
        return Mono.just(notFound().build());
    }

    @GetMapping("/{attachmentId}")
    public Mono<ResponseEntity<Flux<ByteBuffer>>> getMedia(
            @PathVariable UUID messageExternalId, @PathVariable UUID attachmentId
    ) {
        log.info("HTTP GET for {} message external id and {} attachment id called", messageExternalId, attachmentId);
        var message = messageRepository.findByExternalId(messageExternalId);
        if (message.isPresent()) {
            var foundMessage = message.get();
            if (foundMessage instanceof WithMediaAttachmentMetaMessage media) {
                var originUrl = emptyIfNull(media.attachments()).stream()
                        .filter(attachment -> attachment.id().equals(attachmentId))
                        .map(MediaAttachment::originUrl)
                        .findFirst();
                if (originUrl.isPresent()) {
                    return downloadFile(originUrl.get(), null);
                }
            } else {
                log.warn("Message {} does not contain media {}", messageExternalId, attachmentId);
            }
        } else {
            log.error("Cannot find message for given ID: {}", messageExternalId);
        }
        return Mono.just(notFound().build());
    }

    private Mono<ResponseEntity<Flux<ByteBuffer>>> downloadFile(String originUrl, String filename) {
        return fileDownloader.downloadFile(originUrl).map(
                fileResource -> {
                    var contentDispositionBuilder = isNotBlank(filename)
                            ? attachment().filename(filename)
                            : inline();
                    return ResponseEntity.ok()
                            .header(HttpHeaders.CONTENT_TYPE, fileResource.contentType())
                            .header(HttpHeaders.CONTENT_LENGTH, fileResource.contentLength().toString())
                            .header(HttpHeaders.CONTENT_DISPOSITION, contentDispositionBuilder.build().toString())
                            .body(fileResource.buffer());
                });
    }

    private Mono<ResponseEntity<Flux<ByteBuffer>>> downloadIncomingFile(UUID messageExternalId) {
        String filename = messageExternalId.toString();
        return fileService.downloadFile(messageExternalId.toString()).map(
                fileResource -> {
                    var contentDispositionBuilder = isNotBlank(filename)
                            ? attachment().filename(filename)
                            : inline();
                    return ResponseEntity.ok()
                            .header(HttpHeaders.CONTENT_TYPE, fileResource.contentType())
                            .header(HttpHeaders.CONTENT_LENGTH, fileResource.contentLength().toString())
                            .header(HttpHeaders.CONTENT_DISPOSITION, contentDispositionBuilder.build().toString())
                            .body(fileResource.buffer());
                });
    }
}
