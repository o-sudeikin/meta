package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaMediaMessage;
import com.telxira.smsportal.meta.outbound.fileservice.FileService;
import com.telxira.smsportal.meta.outbound.fileservice.RemoteFileDownloader;
import com.telxira.smsportal.meta.outbound.meta.message.ExternalMediaMessageLinkBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
public class FromOriginUrlMediaReceiver {

    private final RemoteFileDownloader fileDownloader;
    private final FileService fileService;
    private final ExternalMediaMessageLinkBuilder linkBuilder;

    public Mono<MetaMessage> receiveMediaFromOriginUrl(MetaMediaMessage message) {
        var messageExternalId = message.externalId();
        log.info("Downloading media for message {}", messageExternalId);
        return fileDownloader.downloadFile(message.originUrl())
                .flatMap(fileResource -> {
                    log.info("Uploading downloaded media for message {}", messageExternalId);
                    return fileService.uploadFile(fileResource.buffer(), fileResource.contentType(),
                            messageExternalId.toString()
                    ).map(uploadedFileUrl -> {
                        log.info("Saving info for stored media for message {}", messageExternalId);
                        return message.originUrl(uploadedFileUrl)
                                .link(linkBuilder.buildExternalLink(messageExternalId))
                                .fileSize(fileResource.contentLength())
                                .mimeType(fileResource.contentType());
                    });
                });
    }
}
