package com.telxira.smsportal.meta.expose;

import com.telxira.smsportal.meta.util.validation.ValidDateStatisticFilter;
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
@ValidDateStatisticFilter(maxRangeDays = 90, message = "The date range must not exceed 90 days")
@Schema(description = "Filters used for counting statistics within a date range.")
public class StatisticsCountFilters {
    @Schema(example = "2023-11-01", description = "The start date of the statistics range (inclusive).")
    @NotNull
    private LocalDate from;
    @Schema(example = "2023-11-30", description = "The end date of the statistics range (inclusive).")
    @NotNull
    private LocalDate to;

    public Instant getInstanceFrom() {
        return from.atStartOfDay().toInstant(UTC);
    }

    public Instant getInstanceTo() {
        return to.atTime(LocalTime.MAX).toInstant(UTC);
    }
}
