package com.telxira.smsportal.meta.core.usecase.validator;

import com.telxira.smsportal.meta.core.require.ChannelMessageValidator;
import com.telxira.smsportal.meta.core.usecase.validator.whatsapp.WhatsAppLocationMessageValidator;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.expose.typed.LocationMessageDataPayload;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static com.telxira.smsportal.meta.core.require.ChannelMessageValidator.ValidationResult.valid;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class WhatsAppLocationMessageValidatorTest {

    private final WhatsAppLocationMessageValidator validator = new WhatsAppLocationMessageValidator();

    @Test
    void shouldAcceptLocationMessage() {
        LocationMessageDataPayload message = LocationMessageDataPayload.builder()
                .latitude("21")
                .longitude("37")
                .build();

        ChannelMessageValidator.ValidationResult result = validator.isValid(OutgoingMessageData.builder().message(message).build());

        assertEquals(valid(), result);
    }

    @ParameterizedTest
    @CsvSource({
            "21,,Longitude is empty!",
            ",37,Latitude is empty!",
            ",,Latitude is empty! and Longitude is empty!"
    })
    void shouldRejectLocationMessageWithInvalidArguments(String lat, String lon, String expectedDescription) {
        LocationMessageDataPayload message = LocationMessageDataPayload.builder()
                .latitude(lat)
                .longitude(lon)
                .build();

        ChannelMessageValidator.ValidationResult result = validator.isValid(OutgoingMessageData.builder().message(message).build());

        assertFalse(result.isValid());
        assertEquals(expectedDescription, result.description());
    }
}
