package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import com.telxira.smsportal.meta.expose.StatusType;
import lombok.Getter;

import static com.telxira.smsportal.meta.expose.StatusType.READ;

@Getter
public class MarkWhatsAppMessageAsReadRequest extends MessageRequest {

    private final StatusType status;
    private final String messageId;

    public MarkWhatsAppMessageAsReadRequest(String messageId) {
        this.status = READ;
        this.messageId = messageId;
    }
}
