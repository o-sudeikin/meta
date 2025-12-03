package com.telxira.smsportal.embeddedsignup.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RegisterPhoneRequest (
        @JsonProperty("messaging_product") String messagingProduct,
        @JsonProperty("pin")String pin) {
}
