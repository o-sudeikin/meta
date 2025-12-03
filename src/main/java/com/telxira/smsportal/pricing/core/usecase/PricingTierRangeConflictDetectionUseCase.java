package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.pricing.adapter.inbound.rest.SetupPricingTierRangeRequest;
import com.telxira.smsportal.pricing.core.model.PricingTierCategory;
import com.telxira.smsportal.pricing.core.model.PricingTierRange;
import com.telxira.smsportal.pricing.core.model.PricingTierRangeException;
import com.telxira.smsportal.pricing.core.service.PricingTierRangeValidator;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class PricingTierRangeConflictDetectionUseCase {

    boolean checkForConflictOnCreation(Map<PricingTierCategory, List<SetupPricingTierRangeRequest.TierRangeData>> tierRangeData,
                                       List<PricingTierRange> existingRanges, LocalDate validFrom) throws PricingTierRangeException {
        validateRequest(tierRangeData);
        validateOverlappingWithExistingRanges(existingRanges, validFrom);
        return false;
    }

    public static void validateOverlappingWithExistingRanges(List<PricingTierRange> existingRanges, LocalDate validFrom) {
        List<PricingTierRange> overlappingRanges = existingRanges.stream()
                .filter(range -> range.getSchedule().validTo() != null && (range.getSchedule().validTo().isEqual(validFrom)
                        || range.getSchedule().validTo().isAfter(validFrom)))
                .toList();

        if (!overlappingRanges.isEmpty()) {
            String overlappingRangesDetails = overlappingRanges.stream()
                    .map(tierRange -> "%s for country %s from %s to %s"
                            .formatted(tierRange.getName(), tierRange.getCountry(), tierRange.getSchedule().validFrom(), tierRange.getSchedule().validTo()))
                    .collect(Collectors.joining(", "));
            throw new PricingTierRangeException("Pricing tier range schedule overlapping for: " + overlappingRangesDetails);
        }
    }

    private static void validateRequest(Map<PricingTierCategory, List<SetupPricingTierRangeRequest.TierRangeData>> tierRangeData) {
        for (Map.Entry<PricingTierCategory, List<SetupPricingTierRangeRequest.TierRangeData>> entry : tierRangeData.entrySet()) {
            PricingTierCategory category = entry.getKey();
            Set<String> duplicateNames = new HashSet<>();

            for (SetupPricingTierRangeRequest.TierRangeData tierData : entry.getValue()) {
                List<SetupPricingTierRangeRequest.TierRangeData> tierRangeDataList = entry.getValue();
                if (!duplicateNames.add(tierData.name())) {
                    throw new PricingTierRangeException(
                            "Duplicate tier name '" + tierData.name() + "' found for category " + category);
                }
                for (int i = 0; i < tierRangeDataList.size() - 1; i++) {
                    SetupPricingTierRangeRequest.TierRangeData current = tierRangeDataList.get(i);
                    SetupPricingTierRangeRequest.TierRangeData next = tierRangeDataList.get(i + 1);

                    if (current.upper() == null) {
                        throw new PricingTierRangeException(
                                "Tier with unlimited upper bound (" + current.name() + ") must be the last tier");
                    }

                    if (next.lower() != current.upper() + 1) {
                        throw new PricingTierRangeException(
                                "Tier '" + next.name() + "' must start with lower = " + (current.upper() + 1) +
                                        ", but starts with " + next.lower());
                    }
                }
                boolean isValid = PricingTierRangeValidator.validate(tierData.lower(), tierData.upper(), tierData.useUpperMax());
                if (!isValid) {
                    throw new PricingTierRangeException("Pricing tier ranges request overlapping for: " + tierData.name());
                }
            }
            duplicateNames.clear();
        }
    }
}
