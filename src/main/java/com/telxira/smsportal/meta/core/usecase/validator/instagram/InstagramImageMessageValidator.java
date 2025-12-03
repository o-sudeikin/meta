package com.telxira.smsportal.meta.core.usecase.validator.instagram;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.require.ChannelMediaMessageValidator;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.outbound.fileservice.RemoteFileDownloader;

import static com.telxira.smsportal.meta.core.require.ChannelMessageValidator.ValidationResult.valid;

public class InstagramImageMessageValidator extends ChannelMediaMessageValidator {
    public InstagramImageMessageValidator(RemoteFileDownloader remoteFileDownloader) {
        super(remoteFileDownloader);
    }

    @Override
    public ChannelType channel() {
        return ChannelType.INSTAGRAM;
    }

    @Override
    public MessageType messageType() {
        return MessageType.IMAGE;
    }

    @Override
    public ValidationResult isValid(OutgoingMessageData message) {
        return valid();
    }

}
