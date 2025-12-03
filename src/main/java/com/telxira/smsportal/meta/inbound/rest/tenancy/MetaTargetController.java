package com.telxira.smsportal.meta.inbound.rest.tenancy;

import com.telxira.smsportal.meta.core.usecase.tenancy.MetaTargetUseCase;
import com.telxira.smsportal.meta.expose.MetaTargetHistoryDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@RestController
@AllArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','USER')")
@RequestMapping("/api/accounts/{accountExternalId}/targets/{targetExternalId}")
public class MetaTargetController {
    private final MetaTargetUseCase targetUseCase;

    @Operation(summary = "Retrieve target from account")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public Mono<MetaTargetHistoryDto> getByAccountIdAndId(@Parameter(example = "00000000-0000-0000-0000-000000000000")
                                                          @PathVariable
                                                          UUID accountExternalId,

                                                          @Parameter(example = "00000000-0000-0000-0000-000000000000")
                                                          @PathVariable
                                                          UUID targetExternalId) {
        return targetUseCase.getByAccountIdAndId(accountExternalId, targetExternalId)
                .map(MetaTargetHistoryDto::from);
    }

    @Operation(summary = "Delete target from account")
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public Mono<Void> deleteTarget(@PathVariable
                                   @Parameter(example = "00000000-0000-0000-0000-000000000000")
                                   UUID accountExternalId,

                                   @PathVariable
                                   @Parameter(example = "00000000-0000-0000-0000-000000000000")
                                   UUID targetExternalId) {
        targetUseCase.deleteByAccountExternalIdAndExternalId(accountExternalId, targetExternalId);
        return Mono.empty();
    }
}
