package com.telxira.smsportal.pricing.core.model;

import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Value;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Deprecated since Meta introduced new pricing analytics. Use {@link DailyPrice} instead
 */
@Deprecated(forRemoval = true)
@Value
public class DailyPrices {
    @NotNull
    LocalDate from;

    @NotNull
    LocalDate to;

    @Getter(AccessLevel.NONE)
    Map<LocalDate, Map<Country, ConversationCategoryPrice>> pricesByDay = new HashMap<>();

    public DailyPrices(LocalDate dateFrom, LocalDate dateTo) {
        if (dateFrom.isAfter(dateTo)) {
            throw new IllegalArgumentException();
        }
        this.from = dateFrom;
        this.to = dateTo;
        int i = 0;
        while (!dateFrom.plusDays(i).equals(dateTo.plusDays(1))) {
            pricesByDay.put(dateFrom.plusDays(i), new HashMap<>());
            i++;
        }
    }

    public DailyPrices addPricing(Pricing pricing) {
        if (pricing.getSchedule().startDate().isAfter(this.to) ||
                (pricing.getSchedule().endDate() != null && pricing.getSchedule().endDate().isBefore(this.from))) {
            throw new IllegalArgumentException();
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
            Map<Country, ConversationCategoryPrice> dailyMap = pricesByDay.get(startFrom.plusDays(i));
            dailyMap.put(pricing.getCountry(), null);
            i++;
        }
        return this;
    }

    public ConversationCategoryPrice getPrice(LocalDate day, @NotNull Country country) {
        if (day.isBefore(this.from) || day.isAfter(this.to)) {
            throw new IllegalArgumentException();
        }
        return pricesByDay.get(day).get(country);
    }

}
