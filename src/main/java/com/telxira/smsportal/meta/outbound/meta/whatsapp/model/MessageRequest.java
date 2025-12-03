package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

@Getter
@EqualsAndHashCode
@ToString
public abstract class MessageRequest {

    private static final String MESSAGING_PRODUCT = "whatsapp";

    private final String messagingProduct;

    public MessageRequest() {
        this.messagingProduct = MESSAGING_PRODUCT;
    }
}
