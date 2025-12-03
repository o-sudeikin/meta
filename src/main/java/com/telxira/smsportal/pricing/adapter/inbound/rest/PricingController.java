package com.telxira.smsportal.pricing.adapter.inbound.rest;

import com.telxira.smsportal.common.security.MetaAccountSecurityValidator;
import com.telxira.smsportal.common.security.annotations.CheckAccountAccess;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.PricingListDto;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.PricingListRowDto;
import com.telxira.smsportal.pricing.core.model.PricingTierEntry;
import com.telxira.smsportal.pricing.core.model.SetupPricingCommand;
import com.telxira.smsportal.pricing.core.model.UpdatePricingCommand;
import com.telxira.smsportal.pricing.core.usecase.DeletePricingUseCase;
import com.telxira.smsportal.pricing.core.usecase.ModifyPricingUseCase;
import com.telxira.smsportal.pricing.core.usecase.RetrievePricingWithMarkingBannedUseCase;
import com.telxira.smsportal.pricing.core.usecase.SetupPricingUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/pricing/{businessAccountId}")
@PreAuthorize("hasAnyRole('ADMIN')")
@SecurityRequirement(name = "Bearer Authentication")
@RequiredArgsConstructor
class PricingController {

    private final RetrievePricingWithMarkingBannedUseCase retrievePricingUseCase;
    private final SetupPricingUseCase setupPricingUseCase;
    private final ModifyPricingUseCase updatePricingUseCase;
    private final DeletePricingUseCase deletePricingUseCase;

    @PostMapping("/price")
    @Operation(summary = "Setup pricing for a countryList")
    Mono<List<PricingListDto>> setupPricing(
            @PathVariable String businessAccountId,
            @RequestBody @Valid SetupPricingRequest request) {

        var tierEntityMap = request.tiers() != null ? request.tiers().entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        requestEntry -> requestEntry.getValue().stream()
                                .map(tierRequest -> new PricingTierEntry(tierRequest.name(), tierRequest.price()))
                                .toList()
                )) : null;

        var cmd = new SetupPricingCommand(
                businessAccountId,
                request.countries(),
                request.price(),
                tierEntityMap,
                request.schedule());
        return setupPricingUseCase.setupPricing(cmd);
    }

    @GetMapping()
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @CheckAccountAccess(validator = MetaAccountSecurityValidator.class)
    @Operation(summary = "Retrieve pricing")
    Mono<List<PricingListRowDto>> getPricing(@PathVariable String businessAccountId) {
        return retrievePricingUseCase.retrievePricing(businessAccountId);
    }

    @PutMapping("/price/{id}")
    @Operation(summary = "Update pricing")
    public Mono<Void> updatePricing(
            @PathVariable Long id,
            @PathVariable String businessAccountId,
            @RequestBody UpdatePriceRequest request) {

        var tierEntityMap = request.tiers() != null ? request.tiers().entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        requestEntry -> requestEntry.getValue().stream()
                                .map(tierRequest -> new PricingTierEntry(tierRequest.name(), tierRequest.price()))
                                .toList()
                )) : null;

        var cmd = new UpdatePricingCommand(id, request.price(), request.schedule(), tierEntityMap, request.updateReason());
        return updatePricingUseCase.modifyPricing(businessAccountId, cmd);

    }

    @DeleteMapping("/price/{id}")
    @Operation(summary = "Delete past pricing or update active pricing end date")
    public Mono<Void> deletePricing(@PathVariable String businessAccountId, @PathVariable Long id) {
        return deletePricingUseCase.delete(businessAccountId, id);
    }

}
