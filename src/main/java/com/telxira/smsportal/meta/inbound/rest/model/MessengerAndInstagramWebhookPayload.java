package com.telxira.smsportal.meta.inbound.rest.model;

import com.telxira.smsportal.meta.expose.typed.template.messenger.MessengerTemplateType;
import lombok.Builder;

import java.util.List;

@Builder
public record MessengerAndInstagramWebhookPayload(
        String object,
        List<Entry> entry
) implements WebhookPayload {

    @Builder
    public record Entry(
            String id,
            Long time,
            List<Messaging> messaging
    ) {

        @Builder
        public record Messaging(
                Sender sender,
                Recipient recipient,
                Long timestamp,
                Message message,
                Postback postback,
                Template template,
                Delivery delivery,
                Read read
        ) {

            public record Sender(String id) {
                // empty by design
            }

            public record Recipient(String id) {
                // empty by design
            }

            @Builder
            public record Postback(
                    String title,
                    String payload,
                    Message.ReplyTo replyTo,
                    String mid
            ){
                //emptyByDesign
            }

            @Builder
            public record Template(
                    MessengerTemplateType type,
                    String couponCode,
                    String payload
            ){
                //emptyByDesign
            }

            @Builder
            public record Message(
                    String mid,
                    String text,
                    ReplyTo replyTo,
                    List<Attachment> attachments,
                    boolean isUnsupported
            ) {

                public record ReplyTo(String mid) {
                    // empty by design
                }

                public record Attachment(
                        MediaAttachmentType type,
                        Payload payload
                ) {

                    public record Payload(String url) {
                        // empty by design
                    }
                }
            }
            @Builder
            public record Delivery(
                    Long watermark,
                    List<String> mids
            ) {

            }
            @Builder
            public record Read(
                    Long watermark
            ) {

            }
        }
    }
}
