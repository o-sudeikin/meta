package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.core.model.ChannelType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.reactive.ReactiveSecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.UUID;

import static org.hamcrest.core.IsEqual.equalTo;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@WebFluxTest(
        controllers = WebhookController.class,
        excludeAutoConfiguration = ReactiveSecurityAutoConfiguration.class
)
class WebhookControllerTest {

    @Autowired
    private WebTestClient webClient;

    @MockBean
    private WebhookVerifier webhookVerifier;

    @MockBean
    private WebhookPayloadHandler payloadHandler;

    @ParameterizedTest
    @EnumSource(ChannelType.class)
    public void shouldVerifyWebhookSuccessfully(ChannelType channel) {
        // given
        String mode = "subscribe";
        int challenge = 666;
        String verifyToken = "VeRiFyToKeN";

        when(webhookVerifier.isValid(mode, verifyToken)).thenReturn(true);

        this.webClient
                // when
                .get().uri(
                        "/api/{channel}/webhooks?hub.mode={mode}&hub.challenge={challenge}&hub.verify_token={token}",
                        channel.encode(), mode, challenge, verifyToken
                ).exchange()
                // then
                .expectStatus().isOk()
                .expectBody().jsonPath("$", equalTo(challenge));
    }

    @ParameterizedTest
    @EnumSource(ChannelType.class)
    public void shouldHandleUnsuccessfulWebhookVerification(ChannelType channel) {
        // given
        UUID accountExternalId = UUID.randomUUID();
        String mode = "subscribe";
        int challenge = 666;
        String verifyToken = "VeRiFyToKeN";

        when(webhookVerifier.isValid(mode, verifyToken)).thenReturn(false);

        this.webClient
                // when
                .get().uri(
                        "/api/{channel}/webhooks?hub.mode={mode}&hub.challenge={challenge}&hub.verify_token={token}",
                        channel.encode(), accountExternalId, mode, challenge, verifyToken
                ).exchange()
                // then
                .expectStatus().is5xxServerError();
    }

    @ParameterizedTest
    @EnumSource(ChannelType.class)
    public void shouldHandleEventSuccessfully(ChannelType channel) {
        // given
        UUID accountExternalId = UUID.randomUUID();
        var payload = """
                {
                  "object": "whatsapp_business_account",
                  "entry": [{
                    "id": "WHATSAPP-BUSINESS-ACCOUNT-ID",
                    "changes": [{
                      "value": {
                        "messaging_product": "whatsapp",
                        "metadata": {
                          "display_phone_number": "PHONE-NUMBER",
                          "phone_number_id": "PHONE-NUMBER-ID"
                        },
                        "statuses": [{
                          "id": "STATUS-ID",
                          "status": "delivered",
                          "timestamp": 456789,
                          "recipient_id": "recipient ID",
                          "conversation": {
                            "id": "ID-OF-CONVERSATION",
                            "origin": {
                              "type": "utility"
                            },
                            "expiration_timestamp": 123
                          },
                          "pricing": {
                            "category": "utility",
                            "pricing_model": "CBP"
                          },
                          "errors": [{
                            "code": 234,
                            "title": "the status error",
                            "message": "very bad status error",
                            "error_data": {
                              "details": "additional information about the status error"
                            }
                          }]
                        }],
                        "messages": [{
                          "id": "msg.id",
                          "from": "from someone",
                          "type": "text",
                          "context": {
                            "id": "context id",
                            "from": "from context",
                            "forwarded": true,
                            "frequently_forwarded": false,
                            "referred_product": {
                              "catalog_id": "cat id",
                              "product_retailer_id": "prod.ret.id"
                            }
                          },
                          "identity": {
                            "acknowledged": "ack",
                            "created_timestamp": "the.timestamp",
                            "hash": "SoMeHaSh"
                          },
                          "text": {
                            "body": "the message body"
                          },
                          "errors": [{
                            "code": 345,
                            "title": "the message error",
                            "message": "very bad message error",
                            "error_data": {
                              "details": "additional information about the message error"
                            }
                          }]
                        }],
                        "errors": [{
                          "code": 456,
                          "title": "the error",
                          "message": "very bad error",
                          "error_data": {
                            "details": "additional information about the error"
                          }
                        }]
                      },
                      "field": "messages"
                    }]
                  }]
                }
                """;

        this.webClient
                // when
                .post()
                .uri(
                        "/api/{channel}/webhooks",
                        channel.encode()
                )
                .contentType(APPLICATION_JSON)
                .bodyValue(payload)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectBody().isEmpty();

        verify(payloadHandler).handle(eq(payload));
    }
}
