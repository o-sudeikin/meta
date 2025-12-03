package com.telxira.smsportal.meta.expose;

import com.telxira.smsportal.meta.core.model.DestinationFilteringMode;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.UUID;

@Builder
public record FilteringDestinationCreateDto(
        @NotNull UUID phoneNumberExternalId,
        @NotNull String destination,
        @NotNull DestinationFilteringMode filteringMode
) {
    // empty by design
}
