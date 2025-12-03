package com.telxira.smsportal.pricing.core.model;

import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Value;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Value
public class DailyPrice {
    @NotNull
    LocalDate from;

    @NotNull
    LocalDate to;

    @Getter(AccessLevel.NONE)
    Map<LocalDate, Map<Country, MessageCategoryPriceMap>> pricesByDay = new HashMap<>();

    public DailyPrice(LocalDate dateFrom, LocalDate dateTo) {
        if (dateFrom.isAfter(dateTo)) {
            throw new IllegalArgumentException("dateFrom can't be after dateTo");
        }
        this.from = dateFrom;
        this.to = dateTo;
        int i = 0;
        while (!dateFrom.plusDays(i).equals(dateTo.plusDays(1))) {
            pricesByDay.put(dateFrom.plusDays(i), new HashMap<>());
            i++;
        }
    }

    public DailyPrice addPricing(Pricing pricing) {
        if (pricing.getSchedule().startDate().isAfter(this.to) ||
                (pricing.getSchedule().endDate() != null && pricing.getSchedule().endDate().isBefore(this.from))) {
            throw new IllegalArgumentException("Pricing schedule is outside of the price range");
        }

        LocalDate startFrom = from;
        LocalDate endTo = to;
        if (pricing.getSchedule().startDate().isAfter(this.from)) {
            startFrom = pricing.getSchedule().startDate();
        }

        if (pricing.getSchedule().endDate() != null && pricing.getSchedule().endDate().isBefore(this.to)) {
            endTo = pricing.getSchedule().endDate();
        }

        int i = 0;
        while (!startFrom.plusDays(i).isAfter(endTo)) {
            Map<Country, MessageCategoryPriceMap> dailyMap = pricesByDay.get(startFrom.plusDays(i));
            MessageCategoryPriceMap messageCategoryPriceMap = buildMap(pricing.getPrice(), pricing.getPricingTiers(), startFrom.plusDays(i));
            dailyMap.put(pricing.getCountry(), messageCategoryPriceMap);
            i++;
        }
        return this;
    }

    public MessageCategoryPriceMap getPriceMap(LocalDate day, @NotNull Country country) {
        if (day.isBefore(this.from) || day.isAfter(this.to)) {
            throw new IllegalArgumentException();
        }
        return pricesByDay.get(day).get(country);
    }

    private static MessageCategoryPriceMap buildMap(MessageCategoryDefaultPrice defaultPrice, List<PricingTier> tiers, LocalDate date) {
        Map<PricingTierCategory, List<PricingTier>> groupedTiers = tiers.stream()
                .collect(Collectors.groupingBy(pricingTier -> {
                    PricingTierRange activeRange = pricingTier.getActiveRange(date).orElseThrow(() -> new IllegalArgumentException("Can't find active range for pricing tier " + pricingTier.getId()));
                    return activeRange.getCategory();
                }));

        Map<PricingTierCategory, List<PricingTierWithRange>> tierMap = new HashMap<>();
        groupedTiers.forEach((category, pricingTierList) -> {
            List<PricingTierWithRange> valueList = pricingTierList.stream()
                    .map(pricingTier -> {
                        PricingTierRange activeRange = pricingTier.getActiveRange(date).orElseThrow(() -> new IllegalArgumentException("Can't find active range for pricing tier " + pricingTier.getId()));
                        return new PricingTierWithRange(activeRange.getName(), pricingTier.getPrice(), activeRange.getLower(), activeRange.getUpper());
                    })
                    .toList();

            tierMap.put(category, valueList);
        });

        return new MessageCategoryPriceMap(defaultPrice, tierMap);
    }

}
