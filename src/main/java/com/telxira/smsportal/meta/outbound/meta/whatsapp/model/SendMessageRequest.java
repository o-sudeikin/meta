package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import com.telxira.smsportal.meta.core.model.message.MessageType;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

@Getter
@EqualsAndHashCode
@ToString
public abstract class SendMessageRequest extends MessageRequest {

    private final String to;
    private final String type;

    public SendMessageRequest(String to, MessageType type) {
        this.to = to;
        this.type = type.encode();
    }
}
