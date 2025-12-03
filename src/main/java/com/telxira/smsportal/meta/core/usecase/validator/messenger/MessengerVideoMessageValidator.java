package com.telxira.smsportal.meta.core.usecase.validator.messenger;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.require.ChannelMediaMessageValidator;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.outbound.fileservice.RemoteFileDownloader;

import static com.telxira.smsportal.meta.core.require.ChannelMessageValidator.ValidationResult.valid;

public class MessengerVideoMessageValidator extends ChannelMediaMessageValidator {

    public MessengerVideoMessageValidator(RemoteFileDownloader remoteFileDownloader) {
        super(remoteFileDownloader);
    }

    @Override
    public ChannelType channel() {
        return ChannelType.MESSENGER;
    }

    @Override
    public MessageType messageType() {
        return MessageType.VIDEO;
    }

    @Override
    public ValidationResult isValid(OutgoingMessageData message) {
        return valid();
    }

}
