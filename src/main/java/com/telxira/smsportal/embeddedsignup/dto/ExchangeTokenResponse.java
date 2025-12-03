package com.telxira.smsportal.embeddedsignup.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ExchangeTokenResponse(
        @JsonProperty("access_token")
        String accessToken,
        @JsonProperty("token_type")
        String tokenType
) {
}
