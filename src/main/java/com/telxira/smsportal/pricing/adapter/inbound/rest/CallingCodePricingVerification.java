package com.telxira.smsportal.pricing.adapter.inbound.rest;

import com.telxira.smsportal.pricing.core.ValidatedPhoneNumbers;
import com.telxira.smsportal.pricing.core.usecase.ValidatePhoneNumbersUseCase;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/pricing/{businessAccountId}/verification")
@PreAuthorize("hasAnyRole('USER')")
@SecurityRequirement(name = "Bearer Authentication")
@RequiredArgsConstructor
public class CallingCodePricingVerification {

    private final ValidatePhoneNumbersUseCase validatePhoneNumbersUseCase;

    @PostMapping
    public Mono<ValidatedPhoneNumbers> validatePhoneNumbers(
            @PathVariable String businessAccountId,
            @RequestBody ContactsValidationRequest request) {
        return validatePhoneNumbersUseCase.validate(businessAccountId, request);
    }

}
