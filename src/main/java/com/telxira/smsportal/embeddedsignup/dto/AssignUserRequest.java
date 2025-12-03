package com.telxira.smsportal.embeddedsignup.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record AssignUserRequest(
        @JsonProperty("user") String userId,
        List<String> tasks) {
}
