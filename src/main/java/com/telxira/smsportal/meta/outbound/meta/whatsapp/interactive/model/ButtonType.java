package com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum ButtonType {
    REPLY("reply");

    private final String code;

    @JsonValue
    public String getCode() {
        return code;
    }
}
