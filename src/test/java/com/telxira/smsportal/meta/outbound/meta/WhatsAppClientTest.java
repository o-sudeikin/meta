package com.telxira.smsportal.meta.outbound.meta;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.WhatsAppClient;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.WhatsAppRestClientConfig;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.SendTextMessageRequest;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMessageRequest;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMessageResponse;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMessageResponse.Contact;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMessageResponse.Message;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.MockBeans;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

import java.util.concurrent.atomic.AtomicReference;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureWireMock(port = 0)
@TestPropertySource(properties = {
        "whatsapp.api.url=http://localhost:${wiremock.server.port}"
})
@MockBeans({
        @MockBean(WhatsAppRestClientConfig.RetryConfig.class)
})
@Import({
        MockedRabbitMqConfig.class,
})
class WhatsAppClientTest {

    @Autowired
    private WhatsAppClient client;

    @Test
    void shouldSendMessageSuccessfully() {
        // given
        stubFor(
                post(urlEqualTo("/3142592/messages"))
                        .withHeader("Authorization", equalTo("Bearer TheAcCeSsToKen"))
                        .withRequestBody(equalToJson("""
                                {
                                  "messaging_product": "whatsapp",
                                  "to": "19512623062",
                                  "type": "text",
                                  "text": {
                                    "body" : "this is a test message"
                                  }
                                }
                                """
                        ))
                        .willReturn(okJson("""
                                {
                                    "messaging_product": "whatsapp",
                                    "contacts": [
                                        {
                                            "input": "19512623062",
                                            "wa_id": "19512623062"
                                        }
                                    ],
                                    "messages": [
                                        {
                                            "id": "wamid.666"
                                        }
                                    ]
                                }
                                """
                        ))
        );

        var request = WhatsAppMessageRequest.builder()
                .accessToken("TheAcCeSsToKen")
                .fromPhoneNumberId("3142592")
                .message(
                        SendTextMessageRequest.builder()
                                .to("19512623062")
                                .message("this is a test message")
                                .build()
                )
                .build();

        // when
        var monoResponse = client.sendMessage(request);

        var response = new AtomicReference<>();
        monoResponse.subscribe(response::set);

        // then
        var expectedResponse = WhatsAppMessageResponse.builder()
                .messagingProduct("whatsapp")
                .contact(
                        Contact.builder()
                                .input("19512623062")
                                .waId("19512623062")
                                .build()
                )
                .message(
                        Message.builder()
                                .id("wamid.666")
                                .build()
                )
                .build();

        await().atMost(1, SECONDS).until(
                () -> expectedResponse.equals(response.get())
        );
    }
}
