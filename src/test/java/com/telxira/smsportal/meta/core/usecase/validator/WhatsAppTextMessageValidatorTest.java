package com.telxira.smsportal.meta.core.usecase.validator;

import com.telxira.smsportal.meta.core.require.ChannelMessageValidator;
import com.telxira.smsportal.meta.core.usecase.validator.whatsapp.WhatsAppTextMessageValidator;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.expose.typed.TextMessageDataPayload;
import org.junit.jupiter.api.Test;

import static com.telxira.smsportal.meta.core.require.ChannelMessageValidator.ValidationResult.valid;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class WhatsAppTextMessageValidatorTest {

    private final WhatsAppTextMessageValidator validator = new WhatsAppTextMessageValidator();

    @Test
    void shouldAcceptTextMessage() {
        TextMessageDataPayload message = TextMessageDataPayload.builder().text("example text").build();

        ChannelMessageValidator.ValidationResult result = validator.isValid(OutgoingMessageData.builder().message(message).build());

        assertEquals(valid(), result);
    }

    @Test
    void shouldRejectTextMessageWithTooLargeText() {
        TextMessageDataPayload message = TextMessageDataPayload.builder().text("example text".repeat(10_000)).build();

        ChannelMessageValidator.ValidationResult result = validator.isValid(OutgoingMessageData.builder().message(message).build());

        assertFalse(result.isValid());
        assertEquals("Text length is too large. Max length: 4096. current: 120000", result.description());
    }

    @Test
    void shouldRejectTextMessageWithBlankText() {
        TextMessageDataPayload message = TextMessageDataPayload.builder().text("").build();

        ChannelMessageValidator.ValidationResult result = validator.isValid(OutgoingMessageData.builder().message(message).build());

        assertFalse(result.isValid());
        assertEquals("Text message is blank!", result.description());
    }

    @Test
    void shouldRejectTextMessageWithNullText() {
        TextMessageDataPayload message = TextMessageDataPayload.builder().text(null).build();

        ChannelMessageValidator.ValidationResult result = validator.isValid(OutgoingMessageData.builder().message(message).build());

        assertFalse(result.isValid());
        assertEquals("Text message is blank!", result.description());
    }

}
