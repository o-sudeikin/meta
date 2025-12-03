package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.core.usecase.UnreadConversationGetUseCase;
import com.telxira.smsportal.meta.core.usecase.UnreadMessagesCounterGetUseCase;
import com.telxira.smsportal.meta.core.vo.AccountId;
import com.telxira.smsportal.meta.core.vo.TargetId;
import com.telxira.smsportal.meta.expose.UnreadConversationDTO;
import com.telxira.smsportal.meta.expose.UnreadMessageCountDTO;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@PreAuthorize("hasAnyRole('ADMIN', 'USER')")
@RestController
@RequiredArgsConstructor
class UnreadMessageCounterController {
    private final UnreadMessagesCounterGetUseCase unreadMessagesCounterUseCase;
    private final UnreadConversationGetUseCase unreadConversationGetUseCase;

    @GetMapping("/api/accounts/{accountId}/targets/{targetId}/count/unread")
    Mono<UnreadMessageCountDTO> retrieveCount(
            @Parameter(description = "ID of account", example = "00000000-0000-0000-0000-000000000000", required = true)
            @PathVariable
            UUID accountId,

            @Parameter(description = "ID of target", example = "11111111-1111-1111-1111-111111111111", required = true)
            @PathVariable
            UUID targetId
    ) {
        return Mono.just(
                unreadMessagesCounterUseCase.findUnreadMessagesCounter(
                        AccountId.of(accountId),
                        TargetId.of(targetId))
        );
    }

    @GetMapping("/api/tenants/{tenantId}/conversations/unread")
    Flux<UnreadConversationDTO> retrieveChats(
            @Parameter(description = "ID of tenant", example = "00000000-0000-0000-0000-000000000000", required = true)
            @PathVariable
            UUID tenantId
    ) {
        return Flux.fromIterable(unreadConversationGetUseCase.findAllByExternalTenantId(tenantId));
    }
}
