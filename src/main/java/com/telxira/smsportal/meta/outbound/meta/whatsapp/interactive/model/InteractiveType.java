package com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum InteractiveType {

    BUTTON("button"),
    LIST("list"),
    PRODUCT("product"),
    PRODUCT_LIST("product_list");

    private final String code;

    @JsonValue
    public String getCode() {
        return code;
    }
}
