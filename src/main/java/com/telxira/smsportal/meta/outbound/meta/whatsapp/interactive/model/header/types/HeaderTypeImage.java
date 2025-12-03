package com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.header.types;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@AllArgsConstructor
public class HeaderTypeImage {
    @JsonProperty("id")
    String id;
    @JsonProperty("link")
    String link;
}
