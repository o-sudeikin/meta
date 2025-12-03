package com.telxira.smsportal.meta.outbound.meta.model;

import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.SendMessageErrorResponse;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;


@ToString
@EqualsAndHashCode
@Getter
public abstract class MessageResponse {

    private final SendMessageErrorResponse.ErrorInfo error;
    private final Boolean success;

    protected MessageResponse(SendMessageErrorResponse.ErrorInfo error, Boolean success) {
        this.error = error;
        this.success = success;
    }

    public abstract String getMessageId();

    public boolean hasError() {
        return error != null;
    }
}
