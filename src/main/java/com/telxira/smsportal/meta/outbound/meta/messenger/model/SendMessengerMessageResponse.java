package com.telxira.smsportal.meta.outbound.meta.messenger.model;

import com.telxira.smsportal.meta.outbound.meta.model.MessageResponse;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.SendMessageErrorResponse;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Getter
public class SendMessengerMessageResponse extends MessageResponse {
    private final String recipientId;
    private final String messageId;

    @Builder
    public SendMessengerMessageResponse(SendMessageErrorResponse.ErrorInfo error, String recipientId, String messageId, Boolean success) {
        super(error, success);
        this.recipientId = recipientId;
        this.messageId = messageId;
    }

    @Override
    public String getMessageId() {
        return this.messageId;
    }

    public static SendMessengerMessageResponse errorResponse(SendMessageErrorResponse.ErrorInfo error) {
        return SendMessengerMessageResponse.builder()
                .error(error)
                .build();
    }
}
