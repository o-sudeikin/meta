package com.telxira.smsportal.meta.core.model;

import com.telxira.smsportal.meta.expose.Encodable;
import lombok.RequiredArgsConstructor;

import static com.telxira.smsportal.meta.core.model.ChannelType.Codes.*;

@RequiredArgsConstructor
public enum ChannelTypeWB implements Encodable {

    WHATSAPP(WHATSAPP_CODE);

    private final String code;

    @Override
    public String encode() {
        return code;
    }

    public static ChannelTypeWB decode(String code) {
        return Decoder.decode(
                ChannelTypeWB.class, code,
                () -> new IllegalArgumentException("Unknown channel = " + code)
        );
    }

    public static class Codes {
        public static final String WHATSAPP_CODE = "whatsapp";
    }
}
