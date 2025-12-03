package com.telxira.smsportal.meta.inbound.rest.tenancy;

import com.telxira.smsportal.meta.core.usecase.tenancy.MetaTenantConfigGetUseCase;
import com.telxira.smsportal.meta.core.usecase.tenancy.MetaTenantUseCase;
import com.telxira.smsportal.meta.expose.tenancy.MetaTenantConfigDto;
import com.telxira.smsportal.meta.expose.tenancy.MetaTenantDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/api/tenants")
public class MetaTenantController {

    private final MetaTenantUseCase tenantUseCase;
    private final MetaTenantConfigGetUseCase tenantConfigGetUseCase;

    @Operation(summary = "Retrieve tenant")
    @GetMapping("/{tenantExternalId}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public Mono<MetaTenantDto> getTenantById(@Parameter(example = "00000000-0000-0000-0000-000000000000")
                                             @PathVariable
                                             UUID tenantExternalId
    ) {
        return tenantUseCase.getByExternalId(tenantExternalId).map(MetaTenantDto::from);
    }

    @Operation(summary = "Create tenant")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public Mono<MetaTenantDto> createTenant(@RequestBody MetaTenantDto input) {
        return tenantUseCase.create(input).map(MetaTenantDto::from);
    }

    @Operation(summary = "Delete tenant")
    @DeleteMapping("/{tenantExternalId}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> delete(
            @Parameter(example = "00000000-0000-0000-0000-000000000000")
            @PathVariable
            UUID tenantExternalId
    ) {
        tenantUseCase.deleteByExternalId(tenantExternalId);
        return Mono.empty();
    }

    @Operation(summary = "Get meta tenant config")
    @GetMapping("/{tenantExternalId}/config")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public Mono<MetaTenantConfigDto> getTenantConfigById(
            @Parameter(example = "00000000-0000-0000-0000-000000000000")
            @PathVariable
            UUID tenantExternalId
    ) {
        return Mono.just(tenantConfigGetUseCase.getByTenantExternalId(tenantExternalId));
    }
}
