package com.telxira.smsportal.meta.expose;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

import java.util.List;
@Builder
public record WhatsAppBusinessProfileDto(
        List<WhatsAppBusinessProfileDataDto> data
) {
    @Builder
    public record WhatsAppBusinessProfileDataDto(
            String about,
            String address,
            String description,
            String email,
            @JsonProperty("messagingProduct")
            String messagingProduct,
            @JsonProperty("profile_picture_url")
            String profilePictureUrl,
            List<String> websites,
            String vertical
    ) {
        // empty by design
    }
}
