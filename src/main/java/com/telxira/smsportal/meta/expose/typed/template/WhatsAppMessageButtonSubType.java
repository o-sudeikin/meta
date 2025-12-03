package com.telxira.smsportal.meta.expose.typed.template;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum WhatsAppMessageButtonSubType {
    COPY_CODE("copy_code"),
    QUICK_REPLY("quick_reply"),
    URL("url"),
    FLOW("flow");

    private final String value;

    @JsonValue
    public String getValue() {
        return value;
    }
}
