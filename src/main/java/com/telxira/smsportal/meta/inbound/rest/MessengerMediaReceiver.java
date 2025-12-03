package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MediaAttachment;
import com.telxira.smsportal.meta.core.model.message.typed.MetaMediaMessage;
import com.telxira.smsportal.meta.core.usecase.ReceiveMessageUseCase.ChannelMediaReceiver;
import com.telxira.smsportal.meta.outbound.fileservice.FileService;
import com.telxira.smsportal.meta.outbound.fileservice.RemoteFileDownloader;
import com.telxira.smsportal.meta.outbound.meta.message.ExternalMediaMessageLinkBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static com.telxira.smsportal.meta.core.model.ChannelType.MESSENGER;
import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;
import static org.apache.commons.lang3.StringUtils.isNotBlank;

@Slf4j
@RequiredArgsConstructor
public class MessengerMediaReceiver implements ChannelMediaReceiver {

    private final FromOriginUrlMediaReceiver fromOriginUrlMediaReceiver;
    private final RemoteFileDownloader fileDownloader;
    private final FileService fileService;
    private final ExternalMediaMessageLinkBuilder linkBuilder;

    @Override
    public ChannelType channel() {
        return MESSENGER;
    }

    @Override
    public Mono<MetaMessage> receiveMedia(MetaPhoneNumber metaPhoneNumber, MetaMediaMessage message) {
        if (isNotBlank(message.originUrl())) {
            return fromOriginUrlMediaReceiver.receiveMediaFromOriginUrl(message);
        }
        if (isNotEmpty(message.attachments())) {
            return receiveMediaFromAttachments(message);
        }
        return Mono.just(message);
    }

    private Mono<MetaMessage> receiveMediaFromAttachments(MetaMediaMessage message) {
        var messageExternalId = message.externalId();
        return Flux.fromIterable(message.attachments())
                .flatMap(attachment -> {
                    var attachmentId = attachment.id();
                    log.info("Downloading media {} for message {}", messageExternalId, attachmentId);
                    return fileDownloader.downloadFile(attachment.originUrl())
                            .flatMap(fileResource -> {
                                log.info("Uploading downloaded media {} for message {}", attachmentId, messageExternalId);
                                return fileService.uploadFile(fileResource.buffer(), fileResource.contentType(),
                                        messageExternalId + "/" + attachmentId
                                ).map(uploadedFileUrl -> {
                                    log.info(
                                            "Saving info for stored media {} for message {}",
                                            messageExternalId, attachmentId
                                    );
                                    return MediaAttachment.builder()
                                            .id(attachmentId)
                                            .type(attachment.type())
                                            .originUrl(uploadedFileUrl)
                                            .link(linkBuilder.buildExternalLink(messageExternalId, attachmentId))
                                            .mimeType(fileResource.contentType())
                                            .fileSize(fileResource.contentLength())
                                            .build();
                                });
                            });
                })
                .collectList()
                .map(message::attachments);
    }
}
