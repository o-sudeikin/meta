package com.telxira.smsportal.meta.core.model;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum MessageDirection {
    OUTGOING("outgoing"),

    INCOMING("incoming");

    private final String code;

    @JsonValue
    public String getCode() {
        return code;
    }
}
