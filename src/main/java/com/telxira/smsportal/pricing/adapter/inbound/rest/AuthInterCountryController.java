package com.telxira.smsportal.pricing.adapter.inbound.rest;

import com.telxira.smsportal.common.security.MetaAccountSecurityValidator;
import com.telxira.smsportal.common.security.annotations.CheckAccountAccess;
import com.telxira.smsportal.meta.core.model.AuthInterCountry;
import com.telxira.smsportal.pricing.core.usecase.AuthInterCountryUseCase;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/auth-international-country/{businessAccountId}")
@PreAuthorize("hasAnyRole('ADMIN')")
@SecurityRequirement(name = "Bearer Authentication")
@RequiredArgsConstructor
class AuthInterCountryController {

    private final AuthInterCountryUseCase authInterCountryUseCase;

    @GetMapping()
    @CheckAccountAccess(validator = MetaAccountSecurityValidator.class)
    public Mono<List<AuthInterCountry>> getAllAuthCountries(@PathVariable String businessAccountId) {
        return authInterCountryUseCase.findAll();
    }

    @GetMapping("/{callingCode}")
    @CheckAccountAccess(validator = MetaAccountSecurityValidator.class)
    public Mono<AuthInterCountry> findByCallingCodeAuthInterCountries(@PathVariable int callingCode) {
        return authInterCountryUseCase.findByCallingCodeAuthInterCountries(callingCode);
    }

    @PostMapping
    @CheckAccountAccess(validator = MetaAccountSecurityValidator.class)
    Mono<AuthInterCountry> saveAuthInterCountry(@PathVariable String businessAccountId,
                                                @RequestBody AuthInterCountry authInterCountry) {
        return authInterCountryUseCase.save(authInterCountry);
    }

}
