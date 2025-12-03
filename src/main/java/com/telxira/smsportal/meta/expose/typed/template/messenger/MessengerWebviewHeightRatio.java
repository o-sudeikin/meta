package com.telxira.smsportal.meta.expose.typed.template.messenger;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum MessengerWebviewHeightRatio {
    COMPACT("compact"),
    TALL("tall"),
    FULL("full");

    private final String value;

    @JsonValue
    public String getValue() {
        return value;
    }
}
