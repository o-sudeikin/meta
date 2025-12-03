package com.telxira.smsportal.meta.core.usecase.validator.whatsapp;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.require.ChannelMediaMessageValidator;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.expose.typed.DocumentMessageDataPayload;
import com.telxira.smsportal.meta.outbound.fileservice.RemoteFileDownloader;
import lombok.extern.slf4j.Slf4j;

import java.util.Set;

@Slf4j
public class WhatsAppDocumentMessageValidator extends ChannelMediaMessageValidator {

    private static final long MAX_DOCUMENT_FILE_SIZE = 104_857_600;
    private static final Set<String> DOCUMENT_SUPPORTED_MEDIA_TYPES = Set.of(
            "text/plain", "application/pdf", "application/vnd.ms-powerpoint",
            "application/msword", "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.openxmlformats-officedocument.presentationml.presentation",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    );

    public WhatsAppDocumentMessageValidator(RemoteFileDownloader remoteFileDownloader) {
        super(remoteFileDownloader);
    }

    @Override
    public ChannelType channel() {
        return ChannelType.WHATSAPP;
    }

    @Override
    public MessageType messageType() {
        return MessageType.DOCUMENT;
    }

    @Override
    public ValidationResult isValid(OutgoingMessageData message) {
        return isMediaValid((DocumentMessageDataPayload) message.getMessage(), MAX_DOCUMENT_FILE_SIZE, DOCUMENT_SUPPORTED_MEDIA_TYPES);
    }

}
