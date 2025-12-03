package com.telxira.smsportal.meta.outbound.meta.messenger.model;

import com.telxira.smsportal.meta.expose.typed.template.messenger.payload.MessengerTemplateMessageDataPayload;
import lombok.Builder;
import lombok.Getter;

@Getter
public class SendMessengerAndInstagramTemplateMessageRequest<T extends MessengerTemplateMessageDataPayload> extends MessengerAndInstagramMessageBody {

    private final Message message;

    @Builder
    public SendMessengerAndInstagramTemplateMessageRequest(String recipientId, String type, T payload) {
        super(recipientId);
        this.message = new Message(new Attachment(type, payload));
    }

    public record Message(Attachment attachment) {
        //empty by design

    }

    public record Attachment<T extends MessengerTemplateMessageDataPayload>(String type, T payload) {
        //empty by design
    }
}
