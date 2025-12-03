package com.telxira.smsportal.meta.expose.typed.template.messenger;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum MessengerWebviewShareButtonState {
    SHOW("show"),
    HIDE("hide");
    private final String value;

    @JsonValue
    public String getValue() {
        return value;
    }
}
