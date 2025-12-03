package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.*;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.header.Header;
import lombok.Builder;
import lombok.Getter;

import static com.telxira.smsportal.meta.core.model.message.MessageType.INTERACTIVE;

@Getter
public class SendInteractiveMessageRequest extends SendMessageRequest {

    private final Interactive interactive;

    @Builder
    public SendInteractiveMessageRequest(String to, InteractiveType type, Action action, Header header, Body body, Footer footer) {
        super(to, INTERACTIVE);
        this.interactive = new Interactive(type, action, header, body, footer);
    }
}
