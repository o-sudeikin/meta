package com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.header;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum HeaderType {

    TEXT("text"),
    VIDEO("video"),
    IMAGE("image"),
    DOCUMENT("document");

    private final String code;

    @JsonValue
    public String getCode() {
        return code;
    }
}
