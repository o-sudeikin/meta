package com.telxira.smsportal.pricing.adapter.inbound.rest;

import com.telxira.smsportal.common.security.MetaAccountSecurityValidator;
import com.telxira.smsportal.common.security.annotations.CheckAccountAccess;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.PricingTierRangeDto;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.PricingTierRangeQueryParams;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.TierRangeStatus;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.TierRangeSummaryInfo;
import com.telxira.smsportal.pricing.core.usecase.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

import static com.telxira.smsportal.pricing.adapter.inbound.rest.PricingTierRangeControllerExamples.PRICING_TIER_RANGE_AVAILABLE_RESPONSE;

@RestController
@RequestMapping("/api/pricing/tier-range/")
@PreAuthorize("hasAnyRole('ADMIN')")
@SecurityRequirement(name = "Bearer Authentication")
@RequiredArgsConstructor
class PricingTierRangeController {
    private final SetupPricingTierRangeUseCase setupPricingTierRangeUseCase;
    private final ModifyPricingTierRangeUseCase modifyTierRangeUseCase;
    private final RetrievePricingTierRangesUseCase retrievePricingTierRangesUseCase;
    private final DeleteTierRangeUseCase deleteTierRangeUseCase;
    private final RetrieveAvailableTierRangesUseCase retrieveAvailableTierRangesUseCase;

    @PostMapping
    @Operation(summary = "Setup batch pricing tier range")
    Mono<List<PricingTierRangeDto>> setupBatch(@RequestBody @Valid SetupPricingTierRangeRequest request) {
        return setupPricingTierRangeUseCase.setup(request);
    }

    @GetMapping
    @Operation(summary = "Retrieve all pricing tier ranges for a given countries for admin with all statuses")
    Mono<Map<String, Map<TierRangeStatus, List<PricingTierRangeDto>>>> retrieveAllPricingTiers(PricingTierRangeQueryParams queryParams) {
        return retrievePricingTierRangesUseCase.retrievePricingTierRanges(false, queryParams.callingCodes(), queryParams.validFrom(), queryParams.validTo());
    }

    @GetMapping("{businessAccountId}")
    @PreAuthorize("hasAnyRole('USER')")
    @CheckAccountAccess(validator = MetaAccountSecurityValidator.class)
    @Operation(summary = "Retrieve all pricing tier ranges for a given countries for customer with only ACTIVE status")
    Mono<Map<String, Map<TierRangeStatus, List<PricingTierRangeDto>>>> retrieveAllPricingTiersForCustomer(@PathVariable String businessAccountId,
                                                                                                          PricingTierRangeQueryParams queryParams) {
        return retrievePricingTierRangesUseCase.retrievePricingTierRanges(true, queryParams.callingCodes(), queryParams.validFrom(), queryParams.validTo());
    }

    @PutMapping
    @Operation(summary = "Update existing active pricing tier range")
    Mono<PricingTierRangeDto> update(@RequestBody @Valid List<PricingTierRangeDto> pricingTierRangeDtos) {
        return modifyTierRangeUseCase.update(pricingTierRangeDtos);
    }

    @DeleteMapping("{id}")
    @Operation(summary = "Delete future pricing tier range")
    Mono<Void> delete(@PathVariable Long id) {
        return deleteTierRangeUseCase.delete(id);
    }

    @DeleteMapping()
    @Operation(summary = "Delete FUTURE tier ranges by batch by given country codes and validity period", responses = {
            @ApiResponse(
                    description = "Successfully deleted only FUTURE tier ranges in given period for given calling codes",
                    responseCode = "200"),
            @ApiResponse(
                    description = "Missing required query param",
                    responseCode = "400")
    })
    Mono<Void> deleteBatch(PricingTierRangeQueryParams queryParams) {
        return deleteTierRangeUseCase.deleteBatch(queryParams.callingCodes(), queryParams.validFrom(), queryParams.validTo());
    }

    @Operation(summary = "Retrieve available tier range info for given calling codes", description = "Tier range info contain data about tier range schedule, status grouped by calling codes")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully found info about tier ranges",
                    content = {@Content(
                            schema = @Schema(implementation = TierRangeSummaryInfo.class),
                            examples = {
                                    @ExampleObject(name = " Successfully fetched", value = PRICING_TIER_RANGE_AVAILABLE_RESPONSE)
                            }
                    )}
            )
    })
    @GetMapping("available")
    Mono<TierRangeSummaryInfo> getAvailablePricingTierRanges(@RequestParam List<Integer> callingCodes) {
        return retrieveAvailableTierRangesUseCase.retrieveAvailableTierRanges(callingCodes);
    }
}
