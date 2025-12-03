package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.meta.core.usecase.CountConversationsUseCase;
import com.telxira.smsportal.meta.core.usecase.CountMessagesUseCase;
import com.telxira.smsportal.meta.expose.ConversationsCountDto;
import com.telxira.smsportal.meta.expose.StatisticsCountFilters;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.UUID;

@RequestMapping("/api/accounts/{businessAccountId}/billings")
@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
class BillingsController {

    private final CountConversationsUseCase conversationsCounter;
    private final CountMessagesUseCase countMessagesUseCase;

    @GetMapping("/conversations")
    public Flux<ConversationsCountDto> countConversations(
            @PathVariable String businessAccountId,
            @ParameterObject @Valid StatisticsCountFilters filters
    ) {
        return conversationsCounter.countConversations(businessAccountId, filters)
                .map(ConversationsCountDto::from);
    }

    @GetMapping("/messages")
    public Flux<ConversationsCountDto> countMessages(
            @PathVariable String businessAccountId,
            @ParameterObject @Valid StatisticsCountFilters filters
    ) {
        return countMessagesUseCase.countMessages(businessAccountId, filters)
                .map(ConversationsCountDto::from);
    }

}
