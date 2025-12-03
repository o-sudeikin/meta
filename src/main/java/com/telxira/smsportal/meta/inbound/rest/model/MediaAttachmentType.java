package com.telxira.smsportal.meta.inbound.rest.model;

import com.fasterxml.jackson.annotation.JsonValue;
import com.telxira.smsportal.meta.expose.Encodable;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum MediaAttachmentType implements Encodable {

    FILE("file"),
    IMAGE("image"),
    VIDEO("video");
    private final String code;

    @JsonValue
    public String encode() {
        return code;
    }
}
