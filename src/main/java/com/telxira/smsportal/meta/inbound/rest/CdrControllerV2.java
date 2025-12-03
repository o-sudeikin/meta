package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.core.usecase.GetCdrFilterMarkerUseCase;
import com.telxira.smsportal.meta.core.usecase.GetCdrsUseCase;
import com.telxira.smsportal.meta.core.vo.TenantId;
import com.telxira.smsportal.meta.expose.CdrDTO;
import com.telxira.smsportal.meta.expose.CdrFilterMarker;
import com.telxira.smsportal.meta.expose.CdrFilterV2;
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
@RequestMapping("v2/api/cdr")
@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
class CdrControllerV2 {

    private final GetCdrsUseCase getCdrsUseCase;
    private final GetCdrFilterMarkerUseCase getCdrFilterMarkerUseCase;

    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Returns the CDRs of messages for given tenant (customer)", useReturnTypeSchema = true),
    })
    @Operation(
            summary = "Returns the CDRs of messages for a specific tenant",
            description = "Shows a list of CDRs from a given tenant (customer)"
    )
    @GetMapping("/{tenantId}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    Mono<Slice<CdrDTO>> getCdrs(@PathVariable("tenantId") UUID tenantId, @ParameterObject CdrFilterV2 cdrFilter, Pageable pageable) {
        return getCdrsUseCase.getCdrsV2(TenantId.of(tenantId), cdrFilter, pageable);
    }

    @Operation(
            summary = "Returns CDR filters for a specific tenant",
            description = "Shows a set of CDR filters for a given tenant"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Returns CDR filters for given tenant", useReturnTypeSchema = true),
    })
    @GetMapping("/{tenantId}/filters")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public Mono<CdrFilterMarker> getCdrFilterMarkers(@PathVariable("tenantId") UUID tenantId) {
        return getCdrFilterMarkerUseCase.generateMarker(TenantId.of(tenantId));
    }

    @Operation(
            summary = "Returns CDR filters for all tenants",
            description = "Shows a set of CDR filters for all tenants"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Returns CDR filters for all tenants", useReturnTypeSchema = true),
    })
    @GetMapping("/filters")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public Mono<CdrFilterMarker> getCdrFilterMarkers() {
        return getCdrFilterMarkerUseCase.generateMarker(TenantId.of(null));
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
    Mono<Slice<CdrDTO>> getCdrs(@ParameterObject CdrFilterV2 cdrFilter, Pageable pageable) {
        return getCdrsUseCase.getCdrsV2(null, cdrFilter, pageable);
    }
}
