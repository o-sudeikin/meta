package com.telxira.smsportal.meta.expose;


import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppBusinessProfileResponse.WhatsAppBusinessProfileData;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.VerticalEnum;
import lombok.Builder;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Builder
public record BusinessProfileRequestDto(
        @Schema(description = "Brief summary about the entity", example = "Leading innovator in AI solutions")
        String about,
        @Schema(description = "Physical or mailing address", example = "1234 Street, City, Country")
        String address,
        @Schema(description = "Detailed description of the entity's purpose and services", example = "Provides comprehensive AI and machine learning services for various industries")
        String description,
        @Schema(description = "Contact email address", example = "contact@example.com")
        String email,
        @Schema(description = "Type of messaging product used for communication", example = "WhatsApp")
        String messagingProduct,
        @Schema(description = "URL to the profile picture image", example = "http://example.com/profile.jpg")
        String profilePictureUrl,
        @Schema(description = "Industry sector the entity operates in", example = "PROF_SERVICES,BEAUTY")
        VerticalEnum vertical,
        @Schema(description = "List of associated websites or online presences", example = "[\"http://example.com\", \"http://example.org\"]")
        List<String> websites
) {
    public static BusinessProfileRequestDto from(WhatsAppBusinessProfileData data) {
        return BusinessProfileRequestDto.builder()
                .messagingProduct(data.messagingProduct())
                .email(data.email())
                .profilePictureUrl(data.profilePictureUrl())
                .about(data.about())
                .description(data.description())
                .address(data.address())
                .vertical(VerticalEnum.valueOf(data.vertical()))
                .websites(data.websites())
                .build();
    }
}
