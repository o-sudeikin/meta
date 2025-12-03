package com.telxira.smsportal.meta.expose.typed.template.messenger;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum MessengerTemplateMediaType {
    IMAGE("image"),
    VIDEO("video");

    private final String value;

    @JsonValue
    public String getValue() {
        return value;
    }
}
