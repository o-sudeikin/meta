package com.telxira.smsportal.meta.expose;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Builder
@Data
@Schema(description = "Request used for counting statistics within a date range.")
public class AdminBalanceOverviewRequest {
    @Schema(example = "2023-11-01", description = "The start date of the statistics range (inclusive).")
    @NotNull
    private LocalDate from;
    @Schema(example = "2023-11-30", description = "The end date of the statistics range (inclusive).")
    @NotNull
    private LocalDate to;
    @Schema(example = "sms-portal", description = "The ID of the application instance")
    @NotNull
    private String appId;

}
