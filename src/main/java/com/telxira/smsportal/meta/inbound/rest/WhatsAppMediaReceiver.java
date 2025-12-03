package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaMediaMessage;
import com.telxira.smsportal.meta.core.usecase.ReceiveMessageUseCase.ChannelMediaReceiver;
import com.telxira.smsportal.meta.outbound.fileservice.FileService;
import com.telxira.smsportal.meta.outbound.meta.message.ExternalMediaMessageLinkBuilder;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.WhatsAppClient;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMediaInfoRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;

@Slf4j
@RequiredArgsConstructor
public class WhatsAppMediaReceiver implements ChannelMediaReceiver {

    private final WhatsAppClient client;
    private final FileService fileService;
    private final ExternalMediaMessageLinkBuilder linkBuilder;

    @Override
    public ChannelType channel() {
        return WHATSAPP;
    }

    @Override
    public Mono<MetaMessage> receiveMedia(MetaPhoneNumber phoneNumber, MetaMediaMessage message) {
        var messageExternalId = message.externalId();
        log.info("Downloading media {} for message {}", message.mediaId(), messageExternalId);

        return client.downloadMedia(
                WhatsAppMediaInfoRequest.builder()
                        .accessToken(phoneNumber.account().accessToken())
                        .fromPhoneNumberId(phoneNumber.source())
                        .mediaId(message.mediaId())
                        .build()
        ).flatMap(media -> {
            log.info("Uploading downloaded media for message {}", messageExternalId);
            return fileService.uploadFile(
                    media.buffer(),
                    message.mimeType(),
                    messageExternalId.toString()
            ).map(uploadedFileUrl -> {
                log.info(
                        "Saving info for stored media for message {}",
                        messageExternalId
                );
                return message
                        .originUrl(uploadedFileUrl)
                        .link(linkBuilder.buildExternalLink(messageExternalId))
                        .fileSize(media.fileSize());
            });
        });
    }
}
