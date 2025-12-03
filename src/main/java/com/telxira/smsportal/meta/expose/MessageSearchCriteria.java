package com.telxira.smsportal.meta.expose;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.Instant;

@Builder
public record MessageSearchCriteria(
        @Schema(example = "2023-12-18T13:06:17.411563400Z")
        Instant from,
        @Schema(example = "2023-12-18T13:06:17.411563400Z")
        Instant to
) {
    // empty by design
}
