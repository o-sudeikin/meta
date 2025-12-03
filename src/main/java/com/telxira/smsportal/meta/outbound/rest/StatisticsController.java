package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.common.security.*;
import com.telxira.smsportal.common.security.annotations.CheckAccountAccess;
import com.telxira.smsportal.meta.core.usecase.CountConversationsUseCase;
import com.telxira.smsportal.meta.core.usecase.CountMessagesUseCase;
import com.telxira.smsportal.meta.core.usecase.UserBalanceOverviewUseCase;
import com.telxira.smsportal.meta.expose.ElementsCountPerDayDto;
import com.telxira.smsportal.meta.expose.ElementsCountPerHourDto;
import com.telxira.smsportal.meta.expose.StatisticsCountFilters;
import com.telxira.smsportal.meta.expose.UserBalanceOverviewData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RequestMapping("/api/accounts/{businessAccountId}/statistics")
@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
class StatisticsController {

    private final CountConversationsUseCase conversationsCounter;
    private final CountMessagesUseCase messagesCounter;
    private final UserBalanceOverviewUseCase userBalanceOverviewUseCase;

    @Operation(summary = "Get statistics for tenant, balance overview")
    @CheckAccountAccess(validator = MetaTenantSecurityValidator.class)
    @GetMapping("/user-balance-overview")
    public Mono<UserBalanceOverviewData> getMessagesStatisticsUserBalanceOverview(
            @Parameter(description = "ID of tenant", example = "00000000-0000-0000-0000-000000000000", required = true)
            @ParameterObject @Valid StatisticsCountFilters filters,
            @PathVariable UUID businessAccountId) {
        return Mono.just(userBalanceOverviewUseCase.getBalanceOverviewStatistics(businessAccountId, filters));
    }

    @CheckAccountAccess(validator = MetaAccountSecurityValidator.class)
    @GetMapping("/conversations")
    public Flux<ElementsCountPerDayDto> countConversations(
            @Parameter(example = "00000000-0000-0000-0000-000000000000")
            @PathVariable
            String businessAccountId,

            @ParameterObject
            @Valid
            StatisticsCountFilters filters
    ) {
        return conversationsCounter.countConversationsPerDay(businessAccountId, filters)
                .map(ElementsCountPerDayDto::from);
    }

    @Operation(summary = "Retrieve statistics about delivered outgoing messages")
    @CheckAccountAccess(validator = MetaAccountSecurityValidator.class)
    @GetMapping("/messages")
    public Flux<ElementsCountPerHourDto> countMessages(
            @Parameter(example = "00000000-0000-0000-0000-000000000000")
            @PathVariable
            UUID businessAccountId,

            @ParameterObject
            @Valid
            StatisticsCountFilters filters
    ) {
        return messagesCounter.countMessagesPerHour(businessAccountId, filters)
                .map(ElementsCountPerHourDto::from);
    }
}