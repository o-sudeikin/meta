package com.telxira.smsportal.meta.outbound.meta.message;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaInteractiveMessage;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.expose.typed.OutgoingInteractiveMessageDataPayload;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.Action;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.Body;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.Footer;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.header.Header;
import lombok.SneakyThrows;
import org.junit.jupiter.api.Test;

import static com.telxira.smsportal.JacksonConfig.defaultObjectMapper;
import static com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.InteractiveType.BUTTON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MetaInteractiveMessageBuilderTest {

    private final ObjectMapper objectMapper = defaultObjectMapper();

    private final MetaInteractiveMessageBuilder builder = new MetaInteractiveMessageBuilder(objectMapper);

    @Test
    public void shouldBuildWhatsAppInteractiveMessage() {
        // given
        OutgoingMessageData data = OutgoingMessageData.builder()
                .message(OutgoingInteractiveMessageDataPayload.builder()
                        .type(BUTTON)
                        .action(Action.builder()
                                .buttonText("button 1").build())
                        .header(Header.builder()
                                .text("header text").build())
                        .body(new Body("body text"))
                        .footer(new Footer("footer text"))
                        .build())
                .build();

        // when
        MetaMessage message = builder.buildMessage(data);

        // then
        assertTrue(message instanceof MetaInteractiveMessage);

        var expectedMessage = new MetaInteractiveMessage()
                .jsonContent(oneLineJson("""
                        {
                          "type": "button",
                          "action": {
                            "button": "button 1"
                          },
                          "header": {
                            "text": "header text"
                          },
                          "body": {
                            "text": "body text"
                          },
                          "footer": {
                            "text": "footer text"
                          }
                        }
                        """));

        assertEquals(expectedMessage, message);
    }

    @SneakyThrows
    private String oneLineJson(String jsonString) {
        JsonNode jsonNode = objectMapper.readTree(jsonString);
        return objectMapper.writeValueAsString(jsonNode);
    }
}
