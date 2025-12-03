package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.common.security.MetaAccountSecurityValidator;
import com.telxira.smsportal.common.security.annotations.CheckAccountAccess;
import com.telxira.smsportal.meta.core.model.DailyMessagesStatistics;
import com.telxira.smsportal.meta.core.model.MonthlyMessagesStatistics;
import com.telxira.smsportal.meta.core.model.balance.MessageDataStatistics;
import com.telxira.smsportal.meta.core.usecase.analytics.RetrieveCurrentMonthMessagesStatisticsUseCase;
import com.telxira.smsportal.meta.core.usecase.analytics.RetrieveCurrentYearMessagesCountUseCase;
import com.telxira.smsportal.meta.core.usecase.analytics.RetrieveDailyStatisticsFromMetaUseCase;
import com.telxira.smsportal.meta.expose.StatisticsCountFilters;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.TimeZone;

import static com.telxira.smsportal.meta.outbound.rest.examples.StatisticMessagesTenantControllerExamples.*;

@PreAuthorize("hasAnyRole('ADMIN','USER')")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class StatisticMessagesTenantController {
    private final RetrieveCurrentMonthMessagesStatisticsUseCase retrieveCurrentMonthMessagesStatisticsUseCase;
    private final RetrieveCurrentYearMessagesCountUseCase retrieveCurrentYearMessagesCountUseCase;
    private final RetrieveDailyStatisticsFromMetaUseCase retrieveDailyStatisticsUseCase;

    @Operation(summary = "Retrieve current month's messaging statistics per day")
    @ApiResponses(value = {
            @ApiResponse(
                    description = "Statistic for current month per WABA. Returns Map with day of month and messages count per that day",
                    responseCode = "200",
                    content = {@Content(schema = @Schema(implementation = DailyMessagesStatistics.class), examples = {
                            @ExampleObject(name = "Statistic for current month", value = RESPONSE_STATISTIC_MONTH),

                    })}),
            @ApiResponse(description = "Error during fetching statistic from Meta",
                    responseCode = "500")
    })
    @CheckAccountAccess(validator = MetaAccountSecurityValidator.class)
    @GetMapping("/statistics/messages/month/current")
    Mono<DailyMessagesStatistics> retrieveCurrentMonthMessagesStatistics(@RequestParam String businessAccountId,
                                                                         @RequestParam(required = false) TimeZone timeZone) {
        return retrieveCurrentMonthMessagesStatisticsUseCase.retrieveCurrentMonthMessagesStatistics(businessAccountId, timeZone);
    }

    @Operation(summary = "Retrieve current year's messaging statistics per month")
    @ApiResponses(value = {
            @ApiResponse(
                    description = "Statistics for current year per WABA. Returns map with month and messages count per that month",
                    responseCode = "200",
                    content = {@Content(schema = @Schema(implementation = MonthlyMessagesStatistics.class), examples = {
                            @ExampleObject(name = "Statistic for current year", value = RESPONSE_STATISTIC_YEAR),
                    })}
            )
    })
    @CheckAccountAccess(validator = MetaAccountSecurityValidator.class)
    @GetMapping("/statistics/messages/year/current")
    Mono<MonthlyMessagesStatistics> retrieveCurrentYearMessagingStatistics(@RequestParam String businessAccountId,
                                                                           @RequestParam(required = false) TimeZone timeZone) {
        return retrieveCurrentYearMessagesCountUseCase.retrieveCurrentYearMessagesStatistics(businessAccountId, timeZone);
    }

    @Operation(summary = "Get statistics for the tenant, including a balance overview. Extended by a few additional days, which should be ignored due to the possibility of missing data.")
    @ApiResponses(value = {
            @ApiResponse(
                    description = "Balance overview for given period",
                    responseCode = "200",
                    content = {@Content(schema = @Schema(implementation = MessageDataStatistics.class), examples = {
                            @ExampleObject(name = "Response for default price (without tiers)", value = RESPONSE_BALANCE_OVERVIEW_DEFAULT),
                            @ExampleObject(name = "Response for tiered price", value = RESPONSE_BALANCE_OVERVIEW_TIERS)
                    })}
            )
    })
    @CheckAccountAccess(validator = MetaAccountSecurityValidator.class)
    @GetMapping("/{businessAccountId}/statistics/messages/user-balance-overview")
    public Mono<MessageDataStatistics> retrieveDailyConversationOverviewStatistics(
            @Parameter(description = "Business account ID", example = "234524573456723452", required = true)
            @ParameterObject @Valid StatisticsCountFilters filters,
            @PathVariable String businessAccountId,
            @Parameter(description = "Time zone for the date calculation", example = "Europe/Warsaw")
            @RequestParam(required = false) TimeZone timeZone) {
        return retrieveDailyStatisticsUseCase.retrieveDailyStatisticsWithCostFromMeta(filters, businessAccountId, timeZone);
    }
}
