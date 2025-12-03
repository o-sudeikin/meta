package com.telxira.smsportal.meta.expose;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum ConversationCategory implements Encodable {

    AUTHENTICATION("authentication"),
    MARKETING("marketing"),
    UTILITY("utility"),
    SERVICE("service"),
    REFERRAL_CONVERSION("referral_conversion");

    private final String code;

    @JsonValue
    public String encode() {
        return code;
    }

    public static ConversationCategory decode(String code) {
        return Encodable.Decoder.decode(
                ConversationCategory.class, code,
                () -> new IllegalArgumentException("Unknown category = " + code)
        );
    }
}
