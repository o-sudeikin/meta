package com.telxira.smsportal.meta.inbound.rest.model;

import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.WhatsAppReason;
import lombok.Builder;

import java.time.Instant;
import java.util.List;

@Builder
// https://developers.facebook.com/docs/whatsapp/cloud-api/webhooks/components
public record WhatsAppWebhookPayload(
        String object,
        List<Entry> entry
) implements WebhookPayload {

    @Builder
    public record Entry(
            String id,
            List<Change> changes
    ) {

        @Builder
        public record Change(
                Value value,
                //TODO: check if we have "messages" here
                //  any other value should be logged
                String field
        ) {

            @Builder
            public record Value(
                    //TODO: it should always be 'whatsapp'
                    //  possible to add validation
                    String messagingProduct,
                    String event,
                    String messageTemplateName,
                    WhatsAppReason reason,
                    Metadata metadata,
                    List<Status> statuses,
                    List<Message> messages,
                    List<ErrorInfo> errors
                    // TODO: there are more fields
            ) {

                @Builder
                public record Metadata(
                        String displayPhoneNumber,
                        String phoneNumberId
                ) {
                    // empty by design
                }

                @Builder
                public record Status(
                        String id,
                        String status,
                        Instant timestamp,
                        String recipientId,
                        Conversation conversation,
                        Pricing pricing,
                        List<ErrorInfo> errors
                ) {

                    @Builder
                    public record Conversation(
                            String id,
                            Instant expirationTimestamp,
                            Origin origin
                    ) {

                        public record Origin(String type) {
                            // empty by design
                        }
                    }

                    @Builder
                    public record Pricing(
                            String category,
                            String pricingModel
                    ) {
                        // empty by design
                    }
                }

                @Builder
                public record Message(

                        String id,
                        String from,
                        MessageType type,

                        Context context,
                        Identity identity,

                        Text text,
                        Image image,
                        Video video,
                        Document document,
                        Location location,
                        Interactive interactive,
                        Button button,

                        // TODO: there are more fields for different message types,

                        Instant timestamp,

                        List<ErrorInfo> errors
                ) {


                    @Builder
                    public record Context(
                            String id,
                            String from,
                            Boolean forwarded,
                            Boolean frequentlyForwarded,
                            ReferredProduct referredProduct
                    ) {

                        @Builder
                        public record ReferredProduct(
                                String catalogId,
                                String productRetailerId
                        ) {
                            // empty by design
                        }
                    }

                    @Builder
                    public record Identity(
                            String acknowledged,
                            String createdTimestamp,
                            String hash
                    ) {
                        // empty by design
                    }

                    public record Text(String body) {
                        // empty by design
                    }

                    public record Image(
                            String id,
                            String sha256,
                            String mimeType,
                            String caption
                    ) {
                        // empty by design
                    }

                    public record Video(
                            String id,
                            String sha256,
                            String mimeType,
                            String caption,
                            String filename
                    ) {
                        // empty by design
                    }

                    public record Document(
                            String id,
                            String sha256,
                            String mimeType,
                            String caption,
                            String filename
                    ) {
                        // empty by design
                    }

                    public record Location(
                            String name,
                            String address,
                            String latitude,
                            String longitude,
                            String url
                    ) {
                        // empty by design
                    }
                }

                @Builder
                public record Interactive(
                        ListReply listReply,
                        String type,
                        ButtonReply buttonReply
                ) {

                    public record ListReply(
                            String description,
                            String id,
                            String title
                    ) {
                        // empty by design
                    }

                    public record ButtonReply(
                            String id,
                            String title
                    ) {
                        // empty by design
                    }

                }

                @Builder
                public record ErrorInfo(
                        Integer code,
                        String title,
                        String message,
                        ErrorData errorData
                ) {
                    public record ErrorData(String details) {
                        // empty by design
                    }
                }

                public record Button(String text, String payload) {
                    // empty by design
                }
            }
        }
    }
}
