package com.telxira.smsportal.meta.core.usecase.validator.messenger;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.require.ChannelMessageValidator;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;

import static com.telxira.smsportal.meta.core.require.ChannelMessageValidator.ValidationResult.valid;

public class MessengerTemplateMessageValidator implements ChannelMessageValidator {

    @Override
    public ChannelType channel() {
        return ChannelType.MESSENGER;
    }

    @Override
    public MessageType messageType() {
        return MessageType.TEMPLATE_MESSENGER;
    }

    @Override
    public ValidationResult isValid(OutgoingMessageData message) {
        return valid();
    }

}
