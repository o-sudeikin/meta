package com.telxira.smsportal.meta.outbound.meta.messenger;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.MessengerMessageRequest;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.SendMessengerAndInstagramTextMessageRequest;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.SendMessengerMessageResponse;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.WhatsAppRestClientConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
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
@Import(MockedRabbitMqConfig.class)
class MessengerClientTest {

    @Autowired
    private MessengerClient client;

    @MockBean
    private WhatsAppRestClientConfig.RetryConfig retryConfig;

    @Test
    public void shouldSendMessageSuccessfully() {
        // given
        stubFor(
                post(urlEqualTo("/3142592/messages?access_token=TheAcCeSsToKen"))
                        .withHeader("Authorization", equalTo("Bearer TheAcCeSsToKen"))
                        .withHeader("content-type", equalTo("application/json"))
                        .withRequestBody(equalToJson("""
                                {
                                    "recipient": {
                                        "id": "19512623062"
                                    },
                                    "message": {
                                        "text": "this is a test message"
                                    }
                                }
                                """
                        ))
                        .willReturn(okJson("""
                                {
                                    "recipient_id": "19512623062",
                                    "message_id": "m.id.1"
                                }
                                """
                        ))
        );

        var request = MessengerMessageRequest.builder()
                .accessToken("TheAcCeSsToKen")
                .senderId("3142592")
                .message(
                        SendMessengerAndInstagramTextMessageRequest.builder()
                                .recipientId("19512623062")
                                .text("this is a test message")
                                .build()
                )
                .build();

        // when
        var monoResponse = client.sendMessage(request);

        var response = new AtomicReference<>();
        monoResponse.subscribe(response::set);

        // then
        var expectedResponse = SendMessengerMessageResponse.builder()
                .messageId("m.id.1")
                .recipientId("19512623062")
                .success(true)
                .build();

        await().atMost(1, SECONDS).until(
                () -> expectedResponse.equals(response.get())
        );
    }
}
