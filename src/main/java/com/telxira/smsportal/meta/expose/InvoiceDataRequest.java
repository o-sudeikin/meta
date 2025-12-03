package com.telxira.smsportal.meta.expose;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

import static java.time.ZoneOffset.UTC;

@Builder
@Data
public class InvoiceDataRequest {

    @Schema(example = "2023-11-01")
    @NotNull
    private LocalDate from;

    @Schema(example = "2023-11-30")
    @NotNull
    private LocalDate to;

    @Schema(example = "sms-portal")
    @NotNull
    private String appId;

    public Instant getInstanceFrom() {
        return from.atStartOfDay().toInstant(UTC);
    }

    public Instant getInstanceTo() {
        return to.atTime(LocalTime.MAX).toInstant(UTC);
    }
}
