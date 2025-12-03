package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import lombok.Builder;

import java.util.List;


@Builder
public record SendMessageResponse(
        String messagingProduct,
        List<Contact> contacts,
        List<Message> messages,
        Boolean success
) {

    public record Contact(
            String input,
            String waId
    ) {
        // empty by design
    }

    public record Message(
            String id
    ) {
        // empty by design
    }
}
