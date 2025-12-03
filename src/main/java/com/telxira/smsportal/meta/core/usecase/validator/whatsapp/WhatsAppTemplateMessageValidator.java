package com.telxira.smsportal.meta.core.usecase.validator.whatsapp;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.require.ChannelMessageValidator;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import lombok.extern.slf4j.Slf4j;

import static com.telxira.smsportal.meta.core.require.ChannelMessageValidator.ValidationResult.valid;

@Slf4j
public class WhatsAppTemplateMessageValidator implements ChannelMessageValidator {

    @Override
    public ChannelType channel() {
        return ChannelType.WHATSAPP;
    }

    @Override
    public MessageType messageType() {
        return MessageType.TEMPLATE_WHATSAPP;
    }

    @Override
    public ValidationResult isValid(OutgoingMessageData message) {
        return valid();
    }

}
