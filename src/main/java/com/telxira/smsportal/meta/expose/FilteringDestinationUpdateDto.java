package com.telxira.smsportal.meta.expose;

import com.telxira.smsportal.meta.core.model.DestinationFilteringMode;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.UUID;

@Builder
public record FilteringDestinationUpdateDto(
        @Schema(description = "Filtering ID", example = "00000000-0000-0000-0000-000000000000")
        @NotNull UUID filterId,
        @Schema(description = "New filtering mode", example = "WHITELIST")
        @NotNull DestinationFilteringMode filteringMode
) {
    // empty by design
}
