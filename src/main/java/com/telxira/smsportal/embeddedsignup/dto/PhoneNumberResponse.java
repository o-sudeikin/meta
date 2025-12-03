package com.telxira.smsportal.embeddedsignup.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PhoneNumberResponse(
        String id,

        @JsonProperty("display_phone_number")
        String displayPhoneNumber,

        @JsonProperty("quality_rating")
        String qualityRating,

        @JsonProperty("platform_type")
        String platformType,

        @JsonProperty("verified_name")
        String verifiedName
) {
}