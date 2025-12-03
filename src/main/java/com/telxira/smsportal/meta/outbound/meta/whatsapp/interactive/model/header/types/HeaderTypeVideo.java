package com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.header.types;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class HeaderTypeVideo {

    @JsonProperty("id")
    String id;
    @JsonProperty("link")
    String link;
}
