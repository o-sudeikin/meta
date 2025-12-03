package com.telxira.smsportal.meta.inbound.rest.tenancy;

import com.telxira.smsportal.meta.core.usecase.ToggleEnableDisableAccountUseCase;
import com.telxira.smsportal.meta.core.usecase.tenancy.MetaAccountUseCase;
import com.telxira.smsportal.meta.expose.tenancy.*;
import com.telxira.smsportal.common.security.JwtClaimsExtractor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@AllArgsConstructor
public class MetaAccountController {

    private final MetaAccountUseCase accountUseCase;
    private final ToggleEnableDisableAccountUseCase toggleEnableDisableChannelUseCase;
    private final JwtClaimsExtractor jwtClaimsExtractor;

    @Operation(summary = "Retrieve all phone numbers for account")
    @GetMapping("/api/accounts/{businessAccountId}/phone_numbers")
    @PreAuthorize("hasAnyRole('USER')")
    public Mono<List<MetaPhoneNumberDto>> getPhoneNumbers(@Parameter(example = "123462346")
                                                          @PathVariable
                                                          String businessAccountId) {
        return accountUseCase.getActivePhoneNumbers(businessAccountId);
    }

    @Operation(summary = "Retrieve account")
    @GetMapping("/api/accounts/{businessAccountId}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public Mono<MetaAccountDto> getAccount(@Parameter(example = "00000000-0000-0000-0000-000000000000")
                                           @PathVariable
                                           String businessAccountId) {
        return accountUseCase.getByBusinessAccountId(businessAccountId);
    }

    @Operation(summary = "Retrieve accounts from tenant")
    @GetMapping("/api/tenants/{tenantExternalId}/accounts")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public Mono<Page<MetaAccountUserDto>> listAccountsForTenant(@Parameter(example = "00000000-0000-0000-0000-000000000000")
                                                                @PathVariable
                                                                UUID tenantExternalId,
                                                                @ParameterObject Pageable pageable) {
        return accountUseCase.listAllByTenantExternalId(tenantExternalId, pageable);
    }

    @Operation(summary = "Retrieve the default account for a tenant")
    @GetMapping("/api/tenants/accounts/default")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Mono<MetaAccountUserDto> getDefaultAccountForTenant() {
        return jwtClaimsExtractor.extractClaims()
                .flatMap(claims -> accountUseCase.getDefaultForTenant(UUID.fromString(claims.customerUUID())))
                .map(MetaAccountUserDto::from);
    }

    @Operation(summary = "Retrieve all accounts")
    @GetMapping("/api/accounts")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public Mono<Page<MetaAccountDto>> listAccounts(@ParameterObject Pageable pageable) {
        return jwtClaimsExtractor.extractClaims()
                .flatMap(claims -> accountUseCase.listAll(claims.appId(), UUID.fromString(claims.customerUUID()), pageable)
                        .map(page -> page.map(MetaAccountDto::from)));
    }

    @Operation(summary = "Create account")
    @PostMapping("/api/accounts")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public Mono<MetaAccountDto> createAccount(@RequestBody MetaAccountInputData input) {
        return accountUseCase.create(input).map(MetaAccountDto::from);
    }

    @Operation(summary = "Update account")
    @PutMapping("/api/accounts/{businessAccountId}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public Mono<MetaAccountDto> updateAccount(@Parameter(example = "00000000-0000-0000-0000-000000000000")
                                              @PathVariable String businessAccountId,
                                              @RequestBody MetaAccountUpdateInputData input) {
        return accountUseCase.update(businessAccountId, input).map(MetaAccountDto::from);
    }

    @Operation(summary = "Enable account")
    @PutMapping("/api/accounts/{businessAccountId}/enable")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public Mono<MetaAccountDto> enableAccount(@Parameter(example = "123456789000")
                                              @PathVariable String businessAccountId) {
        return toggleEnableDisableChannelUseCase.enableAccount(businessAccountId)
                .map(MetaAccountDto::from);
    }

    @Operation(summary = "Disable account")
    @PutMapping("/api/accounts/{businessAccountId}/disable")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public Mono<MetaAccountDto> disableAccount(@Parameter(example = "123456789000")
                                               @PathVariable String businessAccountId) {
        return toggleEnableDisableChannelUseCase.disableAccount(businessAccountId)
                .map(MetaAccountDto::from);
    }

    @Operation(summary = "Delete account")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "No Content - Success", useReturnTypeSchema = true)
    })
    @DeleteMapping("/api/accounts/{businessAccountId}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> deleteAccount(@Parameter(example = "123456789000")
                                    @PathVariable String businessAccountId) {
        accountUseCase.deleteByBusinessAccountId(businessAccountId);
        return Mono.empty();
    }

}
