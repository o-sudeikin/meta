package com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.header.types;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class HeaderTypeDocument {
    @JsonProperty("id")
    String id;
    @JsonProperty("link")
    String link;
    @JsonProperty("filename")
    String fileName;
}
