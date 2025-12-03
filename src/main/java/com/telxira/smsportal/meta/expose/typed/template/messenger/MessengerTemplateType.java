package com.telxira.smsportal.meta.expose.typed.template.messenger;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum MessengerTemplateType {
    GENERIC("generic"),
    RECEIPT("receipt"),
    COUPON("coupon"),
    BUTTON("button"),
    MEDIA("media"),
    PRODUCT("product"),
    LIST("list"),
    OPEN_GRAPH("open_graph");

    private final String value;

    @JsonValue
    public String getValue() {
        return value;
    }
}
