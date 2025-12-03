package com.telxira.smsportal.meta.core.usecase.validator.whatsapp;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.require.ChannelMediaMessageValidator;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.expose.typed.VideoMessageDataPayload;
import com.telxira.smsportal.meta.outbound.fileservice.RemoteFileDownloader;

import java.util.Set;

public class WhatsAppVideoMessageValidator extends ChannelMediaMessageValidator {

    private static final long MAX_VIDEO_FILE_SIZE = 16_777_216;
    private static final Set<String> VIDEO_SUPPORTED_MEDIA_TYPES = Set.of("video/mp4", "video/3gp");

    public WhatsAppVideoMessageValidator(RemoteFileDownloader remoteFileDownloader) {
        super(remoteFileDownloader);
    }

    @Override
    public ChannelType channel() {
        return ChannelType.WHATSAPP;
    }

    @Override
    public MessageType messageType() {
        return MessageType.VIDEO;
    }

    @Override
    public ValidationResult isValid(OutgoingMessageData message) {
        return isMediaValid((VideoMessageDataPayload) message.getMessage(), MAX_VIDEO_FILE_SIZE, VIDEO_SUPPORTED_MEDIA_TYPES);
    }

}
