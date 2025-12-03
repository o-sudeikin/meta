package com.telxira.smsportal.meta.core.usecase.validator.whatsapp;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.require.ChannelMessageValidator;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.expose.typed.TextMessageDataPayload;
import org.apache.commons.lang3.StringUtils;

import static com.telxira.smsportal.meta.core.require.ChannelMessageValidator.ValidationResult.invalid;
import static com.telxira.smsportal.meta.core.require.ChannelMessageValidator.ValidationResult.valid;

public class WhatsAppTextMessageValidator implements ChannelMessageValidator {

    private static final int MAX_TEXT_MESSAGE_LENGTH = 4096;

    @Override
    public ChannelType channel() {
        return ChannelType.WHATSAPP;
    }

    @Override
    public MessageType messageType() {
        return MessageType.TEXT;
    }

    @Override
    public ValidationResult isValid(OutgoingMessageData message) {
        var textMessage = (TextMessageDataPayload) message.getMessage();

        if (StringUtils.isBlank(textMessage.getText())) {
            return invalid("Text message is blank!");
        }

        if (textMessage.getText().length() > MAX_TEXT_MESSAGE_LENGTH) {
            return invalid("Text length is too large. Max length: " + MAX_TEXT_MESSAGE_LENGTH + ". current: " + textMessage.getText().length());
        }

        return valid();
    }

}
