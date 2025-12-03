package com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Row(
        @JsonProperty("id")
        String id,
        @JsonProperty("title")
        String title,
        @JsonProperty("description")
        String description
) {
    // empty by design
}
