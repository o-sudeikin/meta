package com.telxira.smsportal.meta.core.usecase.validator.messenger;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.require.ChannelMessageValidator;

public class MessengerInteractiveMessageValidator implements ChannelMessageValidator {

    @Override
    public ChannelType channel() {
        return ChannelType.MESSENGER;
    }

    @Override
    public MessageType messageType() {
        return MessageType.INTERACTIVE;
    }

}
