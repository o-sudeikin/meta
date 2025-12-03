package com.telxira.smsportal.meta.core.usecase.validator.instagram;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.require.ChannelMessageValidator;

public class InstagramInteractiveMessageValidator implements ChannelMessageValidator {

    @Override
    public ChannelType channel() {
        return ChannelType.INSTAGRAM;
    }

    @Override
    public MessageType messageType() {
        return MessageType.INTERACTIVE;
    }

}
