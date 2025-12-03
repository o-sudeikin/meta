package com.telxira.smsportal.meta.inbound.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.JacksonConfig;
import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.require.ReceiveMessageBuilder;
import com.telxira.smsportal.meta.core.usecase.NormalizePhoneNumberUseCase;
import com.telxira.smsportal.meta.inbound.event.ReceiveWhatsAppMessageEvent;
import com.telxira.smsportal.meta.inbound.event.RegisterWhatsAppMessageStatusEvent;
import com.telxira.smsportal.meta.inbound.rest.WebhookPayloadHandler.ChannelWebhookPayloadHandler;
import com.telxira.smsportal.meta.inbound.rest.model.WhatsAppWebhookPayload;
import com.telxira.smsportal.meta.inbound.rest.model.WhatsAppWebhookPayload.Entry;
import com.telxira.smsportal.meta.inbound.rest.model.WhatsAppWebhookPayload.Entry.Change;
import com.telxira.smsportal.meta.inbound.rest.model.WhatsAppWebhookPayload.Entry.Change.Value;
import com.telxira.smsportal.meta.inbound.rest.model.WhatsAppWebhookPayload.Entry.Change.Value.Message;
import com.telxira.smsportal.meta.inbound.rest.model.WhatsAppWebhookPayload.Entry.Change.Value.Metadata;
import com.telxira.smsportal.meta.inbound.rest.model.WhatsAppWebhookPayload.Entry.Change.Value.Status;
import com.telxira.smsportal.meta.outbound.persistence.MetaAccountEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaPhoneNumberEntityRepository;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static com.telxira.smsportal.meta.core.model.message.MessageType.TEXT;
import static com.telxira.smsportal.meta.expose.StatusType.DELIVERED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class WebhookPayloadHandlerTest {

    private final Map<MessageType, ReceiveMessageBuilder> builders = Map.of(
            TEXT, new ReceiveTextMessageBuilder()
    );

    private final MetaAccountEntityRepository accountRepository = mock(MetaAccountEntityRepository.class);

    private final MetaPhoneNumberEntityRepository phoneNumberRepository = mock(MetaPhoneNumberEntityRepository.class);

    private final ObjectMapper metaObjectMapper = new JacksonConfig().metaObjectMapper();

    private final ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);

    private final NormalizePhoneNumberUseCase normalizer = mock(NormalizePhoneNumberUseCase.class);

    private final List<ChannelWebhookPayloadHandler> handlers = List.of(
            new WhatsAppWebhookPayloadHandler(builders, normalizer, phoneNumberRepository)
    );


    private final WebhookPayloadHandler handler = new WebhookPayloadHandler(
            phoneNumberRepository, accountRepository, metaObjectMapper, publisher, handlers
    );

    @Test
    public void shouldConvertPayload() throws Exception {
        // given
        String jsonPayload = """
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
                          "recipient_id": "recipientId ID",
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

        var expectedPayload = WhatsAppWebhookPayload.builder()
                .object("whatsapp_business_account")
                .entry(List.of(Entry.builder()
                        .id("WHATSAPP-BUSINESS-ACCOUNT-ID")
                        .changes(List.of(Change.builder()
                                .value(Value.builder()
                                        .messagingProduct("whatsapp")
                                        .metadata(Metadata.builder()
                                                .displayPhoneNumber("PHONE-NUMBER")
                                                .phoneNumberId("PHONE-NUMBER-ID").build())
                                        .statuses(List.of(Status.builder()
                                                .id("STATUS-ID")
                                                .status(DELIVERED.encode())
                                                .timestamp(Instant.ofEpochSecond(456789))
                                                .recipientId("recipientId ID")
                                                .conversation(Status.Conversation.builder()
                                                        .id("ID-OF-CONVERSATION")
                                                        .origin(new Status.Conversation.Origin("utility"))
                                                        .expirationTimestamp(Instant.ofEpochSecond(123)).build())
                                                .pricing(Status.Pricing.builder()
                                                        .category("utility")
                                                        .pricingModel("CBP").build())
                                                .errors(List.of(Value.ErrorInfo.builder()
                                                        .code(234)
                                                        .title("the status error")
                                                        .message("very bad status error")
                                                        .errorData(new Value.ErrorInfo.ErrorData("additional information about the status error")).build()))
                                                .build()))
                                        .messages(List.of(Message.builder()
                                                .id("msg.id")
                                                .from("from someone")
                                                .type(TEXT)
                                                .context(Message.Context.builder()
                                                        .id("context id")
                                                        .from("from context")
                                                        .forwarded(true)
                                                        .frequentlyForwarded(false)
                                                        .referredProduct(Message.Context.ReferredProduct.builder()
                                                                .catalogId("cat id")
                                                                .productRetailerId("prod.ret.id")
                                                                .build())
                                                        .build())
                                                .identity(Message.Identity.builder()
                                                        .acknowledged("ack")
                                                        .createdTimestamp("the.timestamp")
                                                        .hash("SoMeHaSh")
                                                        .build())
                                                .text(new Message.Text("the message body"))
                                                .errors(List.of(Value.ErrorInfo.builder()
                                                        .code(345)
                                                        .title("the message error")
                                                        .message("very bad message error")
                                                        .errorData(new Value.ErrorInfo.ErrorData("additional information about the message error")).build()))
                                                .build()))
                                        .errors(List.of(Value.ErrorInfo.builder()
                                                .code(456)
                                                .title("the error")
                                                .message("very bad error")
                                                .errorData(new Value.ErrorInfo.ErrorData("additional information about the error")).build()))
                                        .build())
                                .field("messages")
                                .build()))
                        .build()))
                .build();

        // when
        var payload = metaObjectMapper.readValue(jsonPayload, WhatsAppWebhookPayload.class);

        // then
        assertEquals(expectedPayload, payload);
    }

    @Test
    public void shouldHandleStatuses() {
        // given
        var payload = """
                {
                  "object": "whatsapp_business_account",
                  "entry": [{
                    "id": "ba.id",
                    "changes": [
                      {
                        "value": {
                          "metadata": {
                            "phone_number_id": "123"
                          },
                          "statuses": [
                            { "id": "status 1", "status": "read"   },
                            { "id": "status 2", "status": "failed" }
                          ]
                        }
                      },
                      {
                        "value": {
                          "metadata": {
                            "phone_number_id": "123"
                          },
                          "statuses": [
                            { "id": "status 3", "status": "sent"      },
                            { "id": "status 4", "status": "delivered" },
                            { "id": "status 1", "status": "read"      }
                          ]
                        }
                      }
                    ]
                  }]
                }
                """;

        UUID accountExternalId = UUID.randomUUID();

        MetaAccount account = new MetaAccount().businessAccountId("ba.id").externalId(accountExternalId);
        new MetaPhoneNumber()
                .externalId(accountExternalId)
                .account(account)
                .source("123");

        when(accountRepository.findByBusinessAccountId("ba.id")).thenReturn(Optional.of(account));

        // when
        handler.handle(payload);

        // then
        verify(publisher, times(4)).publishEvent(any(RegisterWhatsAppMessageStatusEvent.class));
    }

    @Test
    public void shouldHandleMessages() {
        // given
        var payload = """
                {
                  "object": "whatsapp_business_account",
                  "entry": [{
                    "id": "ba.id",
                    "changes": [
                      {
                        "value": {
                          "metadata": {
                            "phone_number_id": "123"
                          },
                          "messages": [
                            {
                              "id": "msg 1",
                              "from": "from someone",
                              "type": "text",
                              "text": {
                                "body": "message one"
                              }
                            },
                            {
                              "id": "msg 2",
                              "from": "from someone",
                              "type": "text",
                              "text": {
                                "body": "message two"
                              }
                            }
                          ]
                        }
                      },
                      {
                        "value": {
                          "metadata": {
                            "phone_number_id": "123"
                          },
                          "messages": [
                            {
                              "id": "msg 3",
                              "from": "from someone",
                              "type": "text",
                              "text": {
                                "body": "message one"
                              }
                            },
                            {
                              "id": "msg 4",
                              "from": "from someone",
                              "type": "text",
                              "text": {
                                "body": "message three"
                              }
                            },
                            {
                              "id": "msg 1",
                              "from": "from someone",
                              "type": "text",
                              "text": {
                                "body": "message one"
                              }
                            }
                          ]
                        }
                      }
                    ]
                  }]
                }
                """;

        ChannelType channel = WHATSAPP;
        UUID accountExternalId = UUID.randomUUID();

        MetaAccount metaAccount = MetaAccount.builder().businessAccountId("ba.id").externalId(accountExternalId).build();
        MetaPhoneNumber phoneNumber = new MetaPhoneNumber()
                .account(metaAccount)
                .externalId(UUID.randomUUID())
                .source("123");

        when(accountRepository.findByExternalId(accountExternalId)).thenReturn(Optional.of(metaAccount));
        when(phoneNumberRepository.findBySource("123")).thenReturn(Optional.of(phoneNumber));

        // when
        handler.handle(payload);

        // then
        verify(publisher, times(4)).publishEvent(any(ReceiveWhatsAppMessageEvent.class));
    }

    @Test
    public void shouldSkipHandlingWhileStatusesAndMessagesAreEmpty() {
        // given
        var payload = """
                {
                  "object": "whatsapp_business_account",
                  "entry": [{
                    "id": "ba.id",
                    "changes": []
                  }]
                }
                """;

        ChannelType channel = WHATSAPP;
        UUID accountExternalId = UUID.randomUUID();

        var phoneNumber = new MetaPhoneNumber()
                .account(new MetaAccount().businessAccountId("ba.id"))
                .externalId(accountExternalId);

        when(phoneNumberRepository.findByExternalId(accountExternalId)).thenReturn(Optional.of(phoneNumber));

        // when
        handler.handle(payload);

        // then
        verify(publisher, never()).publishEvent(any());
    }
}
