package com.telxira.smsportal.meta.core.usecase.validator.whatsapp;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.require.ChannelMessageValidator;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.expose.typed.LocationMessageDataPayload;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

import static com.telxira.smsportal.meta.core.require.ChannelMessageValidator.ValidationResult.invalid;

public class WhatsAppLocationMessageValidator implements ChannelMessageValidator {

    @Override
    public ChannelType channel() {
        return ChannelType.WHATSAPP;
    }

    @Override
    public MessageType messageType() {
        return MessageType.LOCATION;
    }

    @Override
    public ValidationResult isValid(OutgoingMessageData message) {
        var locationMessage = (LocationMessageDataPayload) message.getMessage();

        List<String> errors = new ArrayList<>();

        if (StringUtils.isBlank(locationMessage.getLatitude())) {
            errors.add("Latitude is empty!");
        }

        if (StringUtils.isBlank(locationMessage.getLongitude())) {
            errors.add("Longitude is empty!");
        }

        return invalid(errors);
    }

}
