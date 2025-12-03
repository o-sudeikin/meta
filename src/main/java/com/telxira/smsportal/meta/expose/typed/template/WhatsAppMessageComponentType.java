package com.telxira.smsportal.meta.expose.typed.template;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum WhatsAppMessageComponentType {
    BODY("body"),
    HEADER("header"),
    BUTTON("button");

    private final String value;

    @JsonValue
    public String getValue() {
        return value;
    }
}
