package com.telxira.smsportal.meta.expose.typed.template.messenger.button;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum MessengerButtonType {
    WEB_URL("web_url"),
    POSTBACK("postback"),
    PHONE_NUMBER("phone_number"),
    ELEMENT_SHARE("element_share"),
    ACCOUNT_LINK("account_link"),
    ACCOUNT_UNLINK("account_unlink");

    private final String value;

    @JsonValue
    public String getValue() {
        return value;
    }
}
