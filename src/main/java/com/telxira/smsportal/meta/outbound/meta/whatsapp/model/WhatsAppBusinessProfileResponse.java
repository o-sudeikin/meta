package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

import java.util.List;

@Builder
public record WhatsAppBusinessProfileResponse(
        List<WhatsAppBusinessProfileData> data

) {

    @Builder
    public record WhatsAppBusinessProfileData(
            String about,
            String address,
            String description,
            String email,
            @JsonProperty("messaging_product")
            String messagingProduct,
            @JsonProperty("profile_picture_url")
            String profilePictureUrl,
            List<String> websites,
            String vertical
    ) {
        // empty by design
    }
}
