package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.core.usecase.GetCdrsUseCase;
import com.telxira.smsportal.meta.core.vo.TenantId;
import com.telxira.smsportal.meta.expose.CdrDTO;
import com.telxira.smsportal.meta.expose.CdrFilter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.UUID;


@ApiResponses(value = {
        @ApiResponse(responseCode = "401", description = "Unauthorised", content = @Content()),
        @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
})
@RequestMapping("/api/cdr")
@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
class CdrController {

    private final GetCdrsUseCase getCdrsUseCase;

    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Returns the CDRs of messages for given tenant (customer)", useReturnTypeSchema = true),
    })
    @Operation(
            summary = "Returns the CDRs of messages for a specific tenant",
            description = "Shows a list of CDRs from a given tenant (customer)"
    )
    @GetMapping("/{tenantId}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    Mono<Slice<CdrDTO>> getCdrs(@PathVariable("tenantId") UUID tenantId, @ParameterObject CdrFilter cdrFilter, Pageable pageable) {
        return getCdrsUseCase.getCdrs(TenantId.of(tenantId), cdrFilter, pageable);
    }

    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Returns the CDRs of messages", useReturnTypeSchema = true),
    })
    @Operation(
            summary = "Returns the CDRs of messages",
            description = "Shows a list of CDRs"
    )
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN')")
    Mono<Slice<CdrDTO>> getCdrs(@ParameterObject CdrFilter cdrFilter, Pageable pageable) {
        return getCdrsUseCase.getCdrs(null, cdrFilter, pageable);
    }
}
