package com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

import java.util.List;

@Builder
public record Action(
        String catalogId,
        String productRetailerId,
        @JsonProperty("button")
        String buttonText,
        List<Button> buttons,
        List<Section> sections
) {
    // empty by design
}
