package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.common.security.*;
import com.telxira.smsportal.common.security.annotations.CheckAccountAccess;
import com.telxira.smsportal.meta.core.model.DailyMessagingStatistics;
import com.telxira.smsportal.meta.core.model.MonthlyMessagingStatistics;
import com.telxira.smsportal.meta.core.model.balance.ConversationDataStatistics;
import com.telxira.smsportal.meta.core.usecase.UserBalanceOverviewUseCase;
import com.telxira.smsportal.meta.core.usecase.UserDashboardUseCase;
import com.telxira.smsportal.meta.core.usecase.analytics.RetrieveCurrentMonthMessagingStatisticsUseCase;
import com.telxira.smsportal.meta.core.usecase.analytics.RetrieveCurrentYearMessageCountUseCase;
import com.telxira.smsportal.meta.core.usecase.analytics.RetrieveCurrentYearMessagesCountUseCase;
import com.telxira.smsportal.meta.core.usecase.analytics.RetrieveDailyOverviewStatisticsFromMetaUseCase;
import com.telxira.smsportal.meta.expose.StatisticsCountFilters;
import com.telxira.smsportal.meta.expose.UserBalanceOverviewData;
import com.telxira.smsportal.meta.expose.statistics.MonthlyYearCountData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Deprecated since Meta introduced new pricing analytics. Use {@link StatisticMessagesTenantController} instead
 */
@Deprecated(forRemoval = true)
@PreAuthorize("hasAnyRole('ADMIN','USER')")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class StatisticsTenantController {

    private final UserBalanceOverviewUseCase userBalanceOverviewUseCase;
    private final UserDashboardUseCase userDashboardUseCase;
    private final RetrieveCurrentMonthMessagingStatisticsUseCase retrieveCurrentMonthMessagingStatisticsUseCase;
    private final RetrieveCurrentYearMessageCountUseCase retrieveCurrentYearMessageCountUseCase;
    private final RetrieveDailyOverviewStatisticsFromMetaUseCase retrieveDailyOverviewStatisticsUseCase;

    @Operation(summary = "Get statistics for tenant, balance overview")
    @CheckAccountAccess(validator = MetaTenantSecurityValidator.class)
    @GetMapping("/{tenantId}/statistics/user-daily-count")
    public Mono<UserBalanceOverviewData> getMessagesStatisticsUserBalanceOverview(
            @Parameter(description = "ID of tenant", example = "00000000-0000-0000-0000-000000000000", required = true)
            @ParameterObject @Valid StatisticsCountFilters filters,
            @PathVariable UUID tenantId) {
        return Mono.just(userBalanceOverviewUseCase.getBalanceOverviewStatistics(tenantId, filters));
    }

    @Operation(summary = "Get statistics for tenant, dashboard by months")
    @CheckAccountAccess(validator = MetaTenantSecurityValidator.class)
    @GetMapping("/{tenantId}/statistics/user-monthly-count")
    @Deprecated(forRemoval = true)
    public Mono<MonthlyYearCountData> getCountByMonthly(
            @Parameter(description = "ID of tenant", example = "00000000-0000-0000-0000-000000000000", required = true)
            @ParameterObject int year,
            @PathVariable String tenantId) {
        return Mono.just(userDashboardUseCase.getMonthlyCount(tenantId, year));
    }

    @Operation(summary = "Retrieve current month's messaging statistics per day")
    @CheckAccountAccess(validator = MetaAccountSecurityValidator.class)
    @GetMapping("/statistics/month/current")
    @Deprecated(forRemoval = true)
    Mono<DailyMessagingStatistics> retrieveCurrentMonthMessagingStatistics(@RequestParam String businessAccountId) {
        return retrieveCurrentMonthMessagingStatisticsUseCase.retrieveCurrentMonthMessagingStatistics(businessAccountId);
    }

    @Operation(summary = "Retrieve current year's messaging statistics per month")
    @CheckAccountAccess(validator = MetaAccountSecurityValidator.class)
    @GetMapping("/statistics/year/current")
    @Deprecated(forRemoval = true)
    Mono<MonthlyMessagingStatistics> retrieveCurrentYearMessagingStatistics(@RequestParam String businessAccountId) {
        return retrieveCurrentYearMessageCountUseCase.retrieveCurrentYearMessagingStatistics(businessAccountId);
    }

    @Operation(summary = "Get statistics for the tenant, including a balance overview. Extended by a few additional days, which should be ignored due to the possibility of missing data.")
    @CheckAccountAccess(validator = MetaAccountSecurityValidator.class)
    @GetMapping("/{businessAccountId}/statistics/user-balance-overview")
    @Deprecated(forRemoval = true)
    public Mono<ConversationDataStatistics> retrieveDailyConversationOverviewStatistics(
            @Parameter(description = "Business account ID", example = "234524573456723452", required = true)
            @ParameterObject @Valid StatisticsCountFilters filters,
            @PathVariable String businessAccountId) {
        //TODO security TLX-10263
        return retrieveDailyOverviewStatisticsUseCase.retrieveDailyOverviewStatisticsWithCostFromMeta(filters, businessAccountId);
    }

}