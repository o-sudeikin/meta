package com.telxira.smsportal.meta.core.model.message;

import com.fasterxml.jackson.annotation.JsonValue;
import com.telxira.smsportal.meta.expose.Encodable;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum MessageType implements Encodable {

    DOCUMENT("document", "document"),
    TEXT("text", "text"),
    TEMPLATE_WHATSAPP("template_whatsapp", "template"),
    TEMPLATE_MESSENGER("template[messenger]", "template"),
    IMAGE("image", "image"),
    LOCATION("location", "location"),
    VIDEO("video", "video"),
    BUTTON("button", "button"),
    INTERACTIVE("interactive", "interactive"),
    REACTION("reaction", "reaction"),
    UNSUPPORTED("unsupported", "unsupported");

    private final String telxiraCode;

    private final String metaCode;

    public String encode() {
        return metaCode;
    }

    @JsonValue
    public String read() {
        return telxiraCode;
    }

    public static MessageType decode(String metaCode) {
        return Encodable.Decoder.decodeOrNull(MessageType.class, metaCode);
    }
}
