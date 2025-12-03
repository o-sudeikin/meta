package com.telxira.smsportal.embeddedsignup.adapters.inbound.rest;

import com.telxira.smsportal.common.security.JwtClaimsExtractor;
import com.telxira.smsportal.embeddedsignup.dto.WhatsAppSignupRequest;
import com.telxira.smsportal.embeddedsignup.dto.WhatsAppSignupResponse;
import com.telxira.smsportal.embeddedsignup.usecase.WhatsAppSignupCreateCustomerUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RestController
@RequestMapping("/api/signup")
@RequiredArgsConstructor
public class WhatsAppSignupController {

    private final WhatsAppSignupCreateCustomerUseCase createCustomerUseCase;
    private final JwtClaimsExtractor jwtClaimsExtractor;

    @PostMapping
    public Mono<ResponseEntity<WhatsAppSignupResponse>> createMetaAccount(
            @RequestBody WhatsAppSignupRequest request) {
        return jwtClaimsExtractor.extractClaims()
                .flatMap(claims -> createCustomerUseCase.process(
                                request, UUID.fromString(claims.customerUUID()))
                        .map(ResponseEntity::ok)
                );
    }
}
