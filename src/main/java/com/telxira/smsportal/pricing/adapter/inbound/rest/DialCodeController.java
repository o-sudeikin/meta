package com.telxira.smsportal.pricing.adapter.inbound.rest;

import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.DialCodeDto;
import com.telxira.smsportal.pricing.core.usecase.FindAllDialCodesUseCase;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/dial-code")
@PreAuthorize("hasAnyRole('ADMIN', 'USER')")
@SecurityRequirement(name = "Bearer Authentication")
@RequiredArgsConstructor
class DialCodeController {

    private final FindAllDialCodesUseCase findAllDialCodesUseCase;

    @GetMapping()
    public Mono<List<DialCodeDto>> getCountries(
    ) {
        return findAllDialCodesUseCase.findAll();
    }
}
