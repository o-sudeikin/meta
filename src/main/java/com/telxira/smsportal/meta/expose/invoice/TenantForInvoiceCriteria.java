package com.telxira.smsportal.meta.expose.invoice;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

import static java.time.ZoneOffset.UTC;

@Builder
@Getter
@Setter
public class TenantForInvoiceCriteria {

    @Schema(example = "2023-11-01")
    @NotNull
    private LocalDate dateTo;
    private String appId;

    public Instant getInstanceDateTo() {
        return dateTo.plusDays(1).atStartOfDay().toInstant(UTC);
    }
}
