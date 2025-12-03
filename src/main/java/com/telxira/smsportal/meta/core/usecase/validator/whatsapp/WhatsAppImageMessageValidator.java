package com.telxira.smsportal.meta.core.usecase.validator.whatsapp;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.require.ChannelMediaMessageValidator;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.expose.typed.ImageMessageDataPayload;
import com.telxira.smsportal.meta.outbound.fileservice.RemoteFileDownloader;

import java.util.Set;

public class WhatsAppImageMessageValidator extends ChannelMediaMessageValidator {

    private static final long MAX_IMAGE_FILE_SIZE = 5_242_880;
    private static final Set<String> IMAGE_SUPPORTED_MEDIA_TYPES = Set.of("image/jpeg", "image/png");

    public WhatsAppImageMessageValidator(RemoteFileDownloader remoteFileDownloader) {
        super(remoteFileDownloader);
    }

    @Override
    public ChannelType channel() {
        return ChannelType.WHATSAPP;
    }

    @Override
    public MessageType messageType() {
        return MessageType.IMAGE;
    }

    @Override
    public ValidationResult isValid(OutgoingMessageData message) {
        return isMediaValid((ImageMessageDataPayload) message.getMessage(), MAX_IMAGE_FILE_SIZE, IMAGE_SUPPORTED_MEDIA_TYPES);
    }

}
