package com.telxira.smsportal.pricing.core.service;

import com.telxira.smsportal.pricing.core.model.*;
import lombok.experimental.UtilityClass;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

@UtilityClass
public class PricingTierBuilder {

    public static List<PricingTier> buildForSave(Map<PricingTierCategory, List<PricingTierEntry>> tiersMap,
                                                 List<PricingTierRange> rangesFromDb, Pricing pricing, boolean isEligible) {
        if (tiersMap == null || tiersMap.isEmpty()) {
            return Collections.emptyList();
        }

        List<PricingTier> resultList = new ArrayList<>();
        for (Map.Entry<PricingTierCategory, List<PricingTierEntry>> entry : tiersMap.entrySet()) {
            List<PricingTier> coResult = entry.getValue().stream()
                    .map(tierEntry -> rangesFromDb.stream()
                            .filter(rangeFromDb -> rangeFromDb.getName().equals(tierEntry.name()) && rangeFromDb.getCategory().equals(entry.getKey())
                                    && rangeFromDb.getCountry().callingCode() == pricing.getCountry().callingCode())
                            .map(pricingTierRange -> {
                                PricingTier tier = new PricingTier();
                                tier.setPricing(pricing);
                                tier.addRange(pricingTierRange);
                                tier.setPrice(setPrice(tierEntry, entry, isEligible));
                                return tier;
                            })
                            .toList())
                    .flatMap(Collection::stream)
                    .toList();
            resultList.addAll(coResult);
        }
        return resultList;
    }

    public static List<PricingTier> buildForUpdate(Pricing pricing, Map<PricingTierCategory, List<PricingTierEntry>> tierEntries, List<PricingTier> existingTiers, List<PricingTierRange> tierRanges) {
        List<PricingTier> updatedPricingTiers = new ArrayList<>();
        Set<Long> processedTierIds = new HashSet<>();

        // Process incoming tier entries (updates and new ones)
        for (Map.Entry<PricingTierCategory, List<PricingTierEntry>> incomingTierEntry : tierEntries.entrySet()) {
            for (PricingTierEntry entry : incomingTierEntry.getValue()) {
                Optional<PricingTier> existingTierToUpdate = existingTiers.stream()
                        .filter(existingTier -> {
                            PricingTierRange activeRange = existingTier.getRanges().stream()
                                    .filter(range -> range.getSchedule().validFrom().isBefore(LocalDate.now()) &&
                                            (range.getSchedule().validTo() == null || range.getSchedule().validTo().isAfter(LocalDate.now())))
                                    .findFirst().orElseThrow(() -> new PricingTierRangeException("No valid range found for tier %s".formatted(entry.name())));
                            return activeRange.getName().equals(entry.name()) && activeRange.getCategory().equals(incomingTierEntry.getKey());
                        }).findFirst();

                PricingTier updatedTier = existingTierToUpdate
                        .map(pricingTier -> {
                            // Mark this tier as processed
                            processedTierIds.add(pricingTier.getId());
                            return mapFromExisting(entry, pricingTier);
                        })
                        .orElseGet(() -> mapFromNew(pricing, incomingTierEntry, entry, tierRanges));

                updatedPricingTiers.add(updatedTier);
            }
        }

        // Add existing tiers that weren't processed (untouched tiers)
        List<PricingTier> untouchedTiers = existingTiers.stream()
                .filter(existingTier -> existingTier.getId() != null && !processedTierIds.contains(existingTier.getId()))
                .toList();

        updatedPricingTiers.addAll(untouchedTiers);

        return updatedPricingTiers;
    }

    private static BigDecimal setPrice(PricingTierEntry tierEntry, Map.Entry<PricingTierCategory, List<PricingTierEntry>> entry, boolean isEligible) {
        BigDecimal price = tierEntry.price();
        if (entry.getKey() == PricingTierCategory.AUTHENTICATION_INTERNATIONAL && !isEligible) {
            price = BigDecimal.ZERO;
        }
        return price;
    }

    private static PricingTier mapFromNew(Pricing pricing, Map.Entry<PricingTierCategory, List<PricingTierEntry>> incomingTierEntry, PricingTierEntry entry, List<PricingTierRange> tierRanges) {
        PricingTier added = new PricingTier();
        PricingTierRange rangeToAdd = tierRanges.stream()
                .filter(range -> range.getName().equals(entry.name()) && range.getCategory().equals(incomingTierEntry.getKey()))
                .findFirst().orElseThrow(() -> new PricingTierRangeException("No tier range found for tier %s:%s".formatted(incomingTierEntry.getKey(), entry.name())));
        added.setPrice(entry.price());
        added.addRange(rangeToAdd);
        added.setPricing(pricing);
        added.setUpdatedAt(Instant.now());
        return added;
    }

    private static PricingTier mapFromExisting(PricingTierEntry entry, PricingTier existingToUpdate) {
        PricingTier existingUpdated = new PricingTier();
        existingUpdated.setId(existingToUpdate.getId());
        existingUpdated.setRanges(existingToUpdate.getRanges());
        existingUpdated.setPricing(existingToUpdate.getPricing());
        existingUpdated.setPrice(entry.price());
        existingUpdated.setUpdatedAt(Instant.now());
        return existingUpdated;
    }
}
