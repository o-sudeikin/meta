package com.telxira.smsportal.meta.outbound.meta.messenger.model;

import com.telxira.smsportal.meta.inbound.rest.model.MediaAttachmentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
public class SendMessengerAndInstagramAttachmentMessageRequest extends MessengerAndInstagramMessageBody {
    private final Message message;

    @Builder
    public SendMessengerAndInstagramAttachmentMessageRequest(String recipientId, MediaAttachmentType type, String url) {
        super(recipientId);
        this.message = new Message(
                new Message.Attachment(
                        type,
                        new Message.Attachment.Payload(url)
                ));
    }

    @Getter
    @AllArgsConstructor
    public static class Message {
        private Attachment attachment;

        @Getter
        @AllArgsConstructor
        public static class Attachment {
            private MediaAttachmentType type;
            private Payload payload;

            @Getter
            @AllArgsConstructor
            public static class Payload {
                private String url;
            }
        }

    }
}
