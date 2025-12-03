package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import com.telxira.smsportal.meta.outbound.meta.model.MessageResponse;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.SendMessageErrorResponse.ErrorInfo;
import lombok.*;

import java.util.List;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Getter
public class WhatsAppMessageResponse extends MessageResponse {

    private final String messagingProduct;
    private final List<Contact> contacts;
    @Singular
    private final List<Message> messages;


    @Builder
    public WhatsAppMessageResponse(ErrorInfo error,
                                   String messagingProduct,
                                   @Singular List<Contact> contacts,
                                   @Singular List<Message> messages,
                                   Boolean success) {
        super(error, success);
        this.messagingProduct = messagingProduct;
        this.contacts = contacts;
        this.messages = messages;
    }

    @Override
    public String getMessageId() {
        return this.messages.get(0).id();
    }

    @Builder
    public record Contact(
            String input,
            String waId
    ) {
        // empty by design
    }

    @Builder
    public record Message(String id) {
        // empty by design
    }

    public static WhatsAppMessageResponse errorResponse(ErrorInfo error) {
        return WhatsAppMessageResponse.builder()
                .error(error)
                .build();
    }
}
