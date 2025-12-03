package com.telxira.smsportal.pricing.core.model;

import com.telxira.smsportal.meta.expose.Encodable;
import lombok.Getter;

public enum MessageCategory implements Encodable {
    AUTHENTICATION("AUTHENTICATION"),
    AUTHENTICATION_INTERNATIONAL("AUTHENTICATION_INTERNATIONAL"),
    MARKETING("MARKETING"),
    SERVICE("SERVICE"),
    UTILITY("UTILITY");

    @Getter
    private final String code;

    MessageCategory(String code) {
        this.code = code;
    }

    @Override
    public String encode() {
        return code;
    }

    public static MessageCategory decode(String code) {
        return Encodable.Decoder.decode(
                MessageCategory.class, code,
                () -> new IllegalArgumentException("Unknown category = " + code)
        );
    }
}
