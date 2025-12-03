package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.meta.core.usecase.UpdateMessengerBusinessProfileUseCase;
import com.telxira.smsportal.meta.expose.MessengerBusinessProfileRequestDto;
import com.telxira.smsportal.meta.expose.MessengerBusinessProfileUpdateResponseDto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RequestMapping("/api/messenger/profiles/{accountExternalId}")
@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
public class MessengerCompanyProfileController {

    private final UpdateMessengerBusinessProfileUseCase profiler;
    @Operation(summary = "Retrieve business profile information")
    @GetMapping
    public Mono<MessengerBusinessProfileRequestDto> getBusinessProfile(@PathVariable UUID accountExternalId) {
        return null;
//        return profiler.getMessengerBusinessProfile(accountExternalId).map(MessengerBusinessProfileRequestDto::from);
    }
    @Operation(summary = "Update business profile information")
    @PostMapping
    public Mono<MessengerBusinessProfileUpdateResponseDto> updateBusinessProfile(@PathVariable UUID accountExternalId, @RequestBody MessengerBusinessProfileRequestDto businessProfileRequest) {
        return null;
        //        return profiler.updateMessengerBusinessProfile(accountExternalId, businessProfileRequest).map(MessengerBusinessProfileUpdateResponseDto::from);
    }
}
