package com.telxira.smsportal.meta.expose.typed.template;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum WhatsAppParameterType {
    TEXT("text"),
    CURRENCY("currency"),
    DATE_TIME("date_time"),
    IMAGE("image"),
    VIDEO("video"),
    DOCUMENT("document"),
    COUPON_CODE("coupon_code"),
    PAYLOAD("payload");

    private final String name;

    @JsonValue
    public String getValue() {
        return name;
    }
}
