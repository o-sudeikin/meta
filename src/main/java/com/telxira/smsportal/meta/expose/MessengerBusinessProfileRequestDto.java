package com.telxira.smsportal.meta.expose;


import com.telxira.smsportal.meta.outbound.meta.messenger.model.MessengerBusinessProfileData;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
public record MessengerBusinessProfileRequestDto(
        @Schema(description = "Information about the attire or dress code", example = "Casual, Business Casual, Formal")
        String attire,
        @Schema(description = "Biographical information or summary about the messenger", example = "Experienced messenger with a wide network in urban areas.")
        String bio,
        @Schema(description = "Current location of the messenger or operating base", example = "1234 Park Avenue, City, Country")
        String location,
        @Schema(description = "Operating or available hours", example = "Mon-Fri 9:00AM to 5:00PM")
        String hours,
        @Schema(description = "Brief summary about the messenger or messaging service", example = "Reliable and fast document delivery and messaging services.")
        String about,
        @Schema(description = "Contact email address for inquiries or services", example = "contact@messenger.com")
        String email,
        @Schema(description = "Website URL for more information or contact", example = "http://example.com")
        String website
) {
    public static MessengerBusinessProfileRequestDto from(MessengerBusinessProfileData data) {
        return MessengerBusinessProfileRequestDto.builder()
                .about(data.about())
                .email(data.email())
                .website(data.website())
                .attire(data.attire())
                .bio(data.bio())
                .location(data.location())
                .hours(data.hours())
                .build();
    }
}
