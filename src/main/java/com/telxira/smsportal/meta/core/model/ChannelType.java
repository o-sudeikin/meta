package com.telxira.smsportal.meta.core.model;

import com.telxira.smsportal.meta.expose.Encodable;
import lombok.RequiredArgsConstructor;

import static com.telxira.smsportal.meta.core.model.ChannelType.Codes.*;

@RequiredArgsConstructor
public enum ChannelType implements Encodable {

    WHATSAPP(WHATSAPP_CODE),
    MESSENGER(MESSENGER_CODE),
    INSTAGRAM(INSTAGRAM_CODE);

    private final String code;

    @Override
    public String encode() {
        return code;
    }

    public static ChannelType decode(String code) {
        return Encodable.Decoder.decode(
                ChannelType.class, code,
                () -> new IllegalArgumentException("Unknown channel = " + code)
        );
    }

    public static class Codes {
        public static final String WHATSAPP_CODE = "whatsapp";
        public static final String MESSENGER_CODE = "messenger";
        public static final String INSTAGRAM_CODE = "instagram";
    }
}
