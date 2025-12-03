package com.telxira.smsportal.meta.outbound.meta.request;

import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaDestination;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.MetaTarget;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaInteractiveMessage;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.Action;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.Body;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.Footer;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.Interactive;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.header.Header;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.SendInteractiveMessageRequest;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMessageRequest;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.request.SendInteractiveMessageRequestBuilder;
import org.junit.jupiter.api.Test;

import static com.telxira.smsportal.JacksonConfig.defaultObjectMapper;
import static com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.InteractiveType.BUTTON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SendInteractiveMessageRequestBuilderTest {

    private final SendInteractiveMessageRequestBuilder builder
            = new SendInteractiveMessageRequestBuilder(defaultObjectMapper());

    @Test
    public void shouldBuildWhatsAppMessageRequestForInteractive() {
        // given
        MetaAccount metaAccount = new MetaAccount();
        MetaPhoneNumber phoneNumber = new MetaPhoneNumber().account(metaAccount).source("2345234663");
        MetaMessage message = new MetaInteractiveMessage()
                .jsonContent("""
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
                        """)
                .target(new MetaTarget()
                        .metaDestination(new MetaDestination())
                        .phoneNumber(phoneNumber));

        // when
        WhatsAppMessageRequest request = builder.buildRequest(message);

        // then
        assertTrue(request.message() instanceof SendInteractiveMessageRequest);

        var expectedInteractive = Interactive.builder()
                .type(BUTTON)
                .action(Action.builder()
                        .buttonText("button 1").build())
                .header(Header.builder()
                        .text("header text").build())
                .body(new Body("body text"))
                .footer(new Footer("footer text"))
                .build();

        var interactive = ((SendInteractiveMessageRequest) request.message()).getInteractive();

        assertEquals(expectedInteractive, interactive);
    }
}
