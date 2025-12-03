package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.pricing.adapter.inbound.rest.SetupPricingTierRangeRequest;
import com.telxira.smsportal.pricing.core.model.PricingTierCategory;
import com.telxira.smsportal.pricing.core.model.PricingTierRange;
import com.telxira.smsportal.pricing.core.model.PricingTierRangeException;
import com.telxira.smsportal.pricing.core.model.TiersSchedule;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PricingTierRangeConflictDetectionUseCaseTest {
    private final PricingTierRangeConflictDetectionUseCase useCase = new PricingTierRangeConflictDetectionUseCase();

    @Test
    void testCheckForConflicts_NoConflictOnCreation_ShouldReturnFalse() {
        Map<PricingTierCategory, List<SetupPricingTierRangeRequest.TierRangeData>> tierRangeData = mockValidTierRangeData();
        List<PricingTierRange> existingRanges = mockExistingRangesWithoutConflict();
        LocalDate validFrom = LocalDate.now();

        boolean result = useCase.checkForConflictOnCreation(tierRangeData, existingRanges, validFrom);
        assertFalse(result, "Expected no conflicts for valid input data.");
    }

    @Test
    void testCheckForConflictOnCreation_OverlappingRanges_ShouldThrowException() {
        Map<PricingTierCategory, List<SetupPricingTierRangeRequest.TierRangeData>> tierRangeData = mockValidTierRangeData();
        List<PricingTierRange> existingRanges = mockExistingRangesWithConflict();
        LocalDate validFrom = LocalDate.now();

        assertThrows(PricingTierRangeException.class, () ->
                        useCase.checkForConflictOnCreation(tierRangeData, existingRanges, validFrom),
                "Expected PricingTierRangeException due to overlapping ranges.");
    }

    @Test
    void testCheckForConflictOnCreation_InvalidTierRangeRequest_ShouldThrowException() {
        Map<PricingTierCategory, List<SetupPricingTierRangeRequest.TierRangeData>> tierRangeData = mockInvalidTierRangeData();
        List<PricingTierRange> existingRanges = mockExistingRangesWithoutConflict();
        LocalDate validFrom = LocalDate.now();

        assertThrows(PricingTierRangeException.class, () ->
                        useCase.checkForConflictOnCreation(tierRangeData, existingRanges, validFrom),
                "Expected PricingTierRangeException due to invalid tier range request.");
    }

    private Map<PricingTierCategory, List<SetupPricingTierRangeRequest.TierRangeData>> mockValidTierRangeData() {
        return Map.of(
                PricingTierCategory.UTILITY,
                List.of(new SetupPricingTierRangeRequest.TierRangeData("Tier1", 1L, 10L, false))
        );
    }

    private Map<PricingTierCategory, List<SetupPricingTierRangeRequest.TierRangeData>> mockInvalidTierRangeData() {
        return Map.of(
                PricingTierCategory.UTILITY,
                List.of(new SetupPricingTierRangeRequest.TierRangeData("DuplicateTier", 1L, 10L, false),
                        new SetupPricingTierRangeRequest.TierRangeData("DuplicateTier", 11L, 20L, false))
        );
    }

    private List<PricingTierRange> mockExistingRangesWithoutConflict() {
        return List.of(
                PricingTierRange.builder()
                        .name("ExistingTier")
                        .lower(21L)
                        .upper(30L)
                        .schedule(new TiersSchedule(LocalDate.of(2023, 1, 1), LocalDate.of(2023, 12, 31)))
                        .build()
        );
    }

    private List<PricingTierRange> mockExistingRangesWithConflict() {
        return List.of(
                PricingTierRange.builder()
                        .name("OverlappingTier")
                        .lower(1L)
                        .upper(10L)
                        .schedule(new TiersSchedule(LocalDate.of(2023, 1, 1), LocalDate.of(2026, 12, 31)))
                        .build()
        );
    }
}