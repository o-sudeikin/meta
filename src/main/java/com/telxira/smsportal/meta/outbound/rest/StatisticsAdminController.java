package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.common.security.JwtClaimsExtractor;
import com.telxira.smsportal.meta.core.usecase.AdminBalanceOverviewUseCase;
import com.telxira.smsportal.meta.core.usecase.UserDashboardUseCase;
import com.telxira.smsportal.meta.expose.AdminBalanceOverviewRequest;
import com.telxira.smsportal.meta.expose.StatisticsCountFilters;
import com.telxira.smsportal.meta.expose.UserBalanceOverviewData;
import com.telxira.smsportal.meta.expose.statistics.MonthlyYearCountData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.UUID;


@PreAuthorize("hasAnyRole('ADMIN')")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/statistics")
public class StatisticsAdminController {

    private final AdminBalanceOverviewUseCase adminBalanceOverviewUseCase;
    private final UserDashboardUseCase userDashboardUseCase;
    private final JwtClaimsExtractor jwtClaimsExtractor;

    @Operation(summary = "Get statistics for all tenants, balance overview")
    @GetMapping("/user-balance-overview")
    public Mono<UserBalanceOverviewData> getMessagesStatisticsUserBalanceOverview(
            @ParameterObject @Valid AdminBalanceOverviewRequest request) {
        StatisticsCountFilters filter = StatisticsCountFilters.builder().to(request.getTo()).from(request.getFrom()).build();
        return jwtClaimsExtractor.extractClaims()
                .flatMap(claims -> {
                    return Mono.fromCallable(() -> adminBalanceOverviewUseCase.getBalanceOverviewStatistics(request.getAppId(), filter, UUID.fromString(claims.customerUUID())))
                            .subscribeOn(Schedulers.boundedElastic());
                });
    }

    @Operation(summary = "Get statistics for all tenant, dashboard by months")
    @GetMapping("/user-monthly-count")
    public Mono<MonthlyYearCountData> getCountByMonthly(
            @Parameter(description = "The year for which the statistics are returned",
                    example = "2023")
            @RequestParam int year,
            @Parameter(description = "The ID of the application instance",
                    example = "sms-portal")
            @RequestParam String appId) {
        return jwtClaimsExtractor.extractClaims()
                .flatMap(claims -> {
                    return Mono.fromCallable(() -> userDashboardUseCase.getMonthlyCountByAppId(appId, year, UUID.fromString(claims.customerUUID())))
                            .subscribeOn(Schedulers.boundedElastic());
                });
    }

}
