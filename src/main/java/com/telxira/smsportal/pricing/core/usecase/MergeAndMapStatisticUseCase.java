package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.meta.core.model.MessageAnalyticsDataPoint;
import com.telxira.smsportal.meta.core.model.balance.CategoryData;
import com.telxira.smsportal.meta.core.model.balance.MessageCountryData;
import com.telxira.smsportal.meta.core.model.balance.MessageDailyData;
import com.telxira.smsportal.meta.core.model.balance.MessageDataStatistics;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.DialCodeDto;
import com.telxira.smsportal.pricing.core.model.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

@Service
public class MergeAndMapStatisticUseCase {

    public MessageDataStatistics mapDailyStatistics(List<MessageDailyPricedDataPoint> dailyPricedDataPoints, Instant start,
                                                    Instant end, ZoneId zone) {
        LocalDate startDate = start.atZone(zone).toLocalDate();
        LocalDate endDate = end.atZone(zone).toLocalDate();

        MessageDataStatistics result = createEmptyDailyStats(startDate, endDate);
        for (MessageDailyPricedDataPoint point : dailyPricedDataPoints) {
            MessageDailyData dailyData = result.dailyStats().get(point.date());
            if (dailyData == null) {
                MessageCountryData countryData = createMessageCountryData(point);
                Map<String, MessageCountryData> countryMap = new HashMap<>();
                countryMap.put(point.dialCode().countryCode(), countryData);

                result.dailyStats().put(point.date(), new MessageDailyData(countryMap));
            } else {
                Map<String, MessageCountryData> countries = dailyData.countries();
                String countryCode = point.dialCode().countryCode();
                if (countries.containsKey(countryCode)) {
                    MessageCountryData countryData = countries.get(countryCode);
                    Map<MessageCategory, CategoryData> defaultCategories = countryData.defaultCategories();
                    Map<PricingTierCategory, CategoryData> tiersCategories = countryData.tiers();

                    if (usedDefaultPrice(point)) {
                        CategoryData existingDefaultCategoryData = defaultCategories.get(point.defaultCategory());
                        CategoryData data = existingDefaultCategoryData == null
                                ? new CategoryData(point.volume(), point.price())
                                : new CategoryData(existingDefaultCategoryData.getAmount() + point.volume(),
                                point.price());
                        defaultCategories.put(point.defaultCategory(), data);
                    } else {
                        CategoryData existingTieredCategoryData = tiersCategories.get(point.tierCategory());
                        CategoryData data = existingTieredCategoryData == null
                                ? new CategoryData(point.volume(), point.price())
                                : new CategoryData(existingTieredCategoryData.getAmount() + point.volume(),
                                point.price());
                        tiersCategories.put(point.tierCategory(), data);
                    }
                } else {
                    MessageCountryData countryData = createMessageCountryData(point);
                    countries.put(countryCode, countryData);
                }
            }
        }
        return result;
    }

    private static MessageCountryData createMessageCountryData(MessageDailyPricedDataPoint point) {
        Map<MessageCategory, CategoryData> defaultCategories = new HashMap<>();
        Map<PricingTierCategory, CategoryData> tiersCategories = new HashMap<>();
        CategoryData categoryData = new CategoryData(point.volume(), point.price());
        if (usedDefaultPrice(point)) {
            defaultCategories.put(point.defaultCategory(), categoryData);
        } else {
            tiersCategories.put(point.tierCategory(), categoryData);
        }
        MessageCountryData countryData = new MessageCountryData(defaultCategories, tiersCategories);
        return countryData;
    }

    public List<MessageDailyPricedDataPoint> merge(List<MessageAnalyticsDataPoint> messageAnalytics, Optional<DailyPrice> dailyPrice,
                                                   Map<String, DialCodeDto> dialCodeMap, ZoneId timeZone) {
        if (messageAnalytics == null) {
            return Collections.emptyList();
        }

        boolean isPricingValid = validatePriceExistenceForDataFromMessageAnalytics(messageAnalytics, dailyPrice, dialCodeMap, timeZone);
        if (!isPricingValid) {
            return Collections.emptyList();
        }

        //after validation we are sure that dailyPrice is present
        assert dailyPrice.isPresent();

        List<MessageDailyPricedDataPoint> result = new ArrayList<>();
        for (MessageAnalyticsDataPoint dataPoint : messageAnalytics) {
            LocalDate dataPointDate = dataPoint.start().atZone(timeZone).toLocalDate();
            DialCodeDto dialCodeDto = dialCodeMap.get(dataPoint.country());

            MessageCategoryPriceMap messageCategoryPriceMap = dailyPrice.get().getPriceMap(dataPointDate, new Country(Integer.parseInt(dialCodeDto.dialCode())));
            MessageCategoryDefaultPrice defaultPrice = messageCategoryPriceMap.defaultPrice();
            Map<PricingTierCategory, List<PricingTierWithRange>> tierPrices = messageCategoryPriceMap.tiers();

            MessageDailyPricedDataPoint mergedEntry = mergeEntry(dataPoint, defaultPrice, tierPrices, dialCodeMap, timeZone);
            result.add(mergedEntry);
        }

        return result;
    }

    private static boolean usedDefaultPrice(MessageDailyPricedDataPoint point) {
        return point.defaultCategory() != null && point.tierCategory() == null && point.tierName() == null;
    }


    private MessageDailyPricedDataPoint mergeEntry(MessageAnalyticsDataPoint metaDataPoint, MessageCategoryDefaultPrice defaultPrice, Map<PricingTierCategory,
            List<PricingTierWithRange>> tierPrices, Map<String, DialCodeDto> dialCodeMap, ZoneId zone) {
        DialCodeDto dialCode = dialCodeMap.get(metaDataPoint.country());

        if (useTiers(metaDataPoint)) {
            return processTierBasedPricing(metaDataPoint, defaultPrice, tierPrices, zone, dialCode);
        } else {
            return buildMessageDailyPricedDataPointFromDefault(metaDataPoint, defaultPrice, zone, dialCode);
        }
    }

    private boolean useTiers(MessageAnalyticsDataPoint metaDataPoint) {
        return metaDataPoint.tier() != null && !metaDataPoint.tier().isEmpty() && !metaDataPoint.tier().contains("MAX");
    }

    private MessageDailyPricedDataPoint processTierBasedPricing(MessageAnalyticsDataPoint metaDataPoint, MessageCategoryDefaultPrice defaultPrice,
                                                                Map<PricingTierCategory, List<PricingTierWithRange>> tierPrices, ZoneId zone, DialCodeDto dialCode) {
        if (tierPrices.isEmpty()) {
            return buildMessageDailyPricedDataPointFromDefault(metaDataPoint, defaultPrice, zone, dialCode);
        }
        String[] tierRanges = metaDataPoint.tier().split(":");
        Long lower = Long.valueOf(tierRanges[0]);
        Long upper = Long.valueOf(tierRanges[1]);

        Optional<PricingTierCategory> tierCategoryOpt = PricingTierCategory.from(metaDataPoint.pricingCategory().getCode());
        if (tierCategoryOpt.isEmpty()) {
            throw new IllegalArgumentException("Can't find PricingTierCategory from value " + metaDataPoint.pricingCategory().getCode());
        }
        PricingTierCategory tierCategory = tierCategoryOpt.get();
        if (tierPrices.get(tierCategory) == null) {
            return buildMessageDailyPricedDataPointFromDefault(metaDataPoint, defaultPrice, zone, dialCode);
        }
        List<PricingTierWithRange> tiersWithRanges = tierPrices.get(tierCategory).stream()
                .sorted(Comparator.comparing(PricingTierWithRange::lower))
                .toList();

        if (tiersWithRanges.isEmpty()) {
            return buildMessageDailyPricedDataPointFromDefault(metaDataPoint, defaultPrice, zone, dialCode);
        }

        PricingTierWithRange pricingTierWithRange = tiersWithRanges.stream()
                .filter(tierWithRange -> Objects.equals(tierWithRange.lower(), lower) && Objects.equals(tierWithRange.upper(), upper))
                .findFirst()
                .orElseGet(() -> tiersWithRanges.get(tiersWithRanges.size() - 1));

        return buildMessageDailyPricedDataPointFromTier(metaDataPoint, zone, tierCategory, pricingTierWithRange, dialCode);
    }


    private static MessageDailyPricedDataPoint buildMessageDailyPricedDataPointFromDefault(MessageAnalyticsDataPoint metaDataPoint, MessageCategoryDefaultPrice defaultPrice, ZoneId zone, DialCodeDto dialCode) {
        return new MessageDailyPricedDataPoint(metaDataPoint.start().atZone(zone).toLocalDate(),
                metaDataPoint.volume(), metaDataPoint.pricingCategory(), null, null,
                dialCode, defaultPrice.getCategoryPrice(metaDataPoint.pricingCategory().getCode()));
    }

    private static MessageDailyPricedDataPoint buildMessageDailyPricedDataPointFromTier(MessageAnalyticsDataPoint metaDataPoint, ZoneId zone, PricingTierCategory tierCategory, PricingTierWithRange pricingTierWithRange, DialCodeDto dialCode) {
        return new MessageDailyPricedDataPoint(
                metaDataPoint.start().atZone(zone).toLocalDate(),
                metaDataPoint.volume(), null, tierCategory,
                pricingTierWithRange.name(), dialCode,
                pricingTierWithRange.price());
    }


    private static MessageDataStatistics createEmptyDailyStats(LocalDate startDate, LocalDate endDate) {
        MessageDataStatistics result = new MessageDataStatistics(new TreeMap<>(Comparator.reverseOrder()));
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            result.dailyStats().put(date, null);
        }
        return result;
    }


    private boolean validatePriceExistenceForDataFromMessageAnalytics(List<MessageAnalyticsDataPoint> messageAnalytics, Optional<DailyPrice> dailyPrice, Map<String, DialCodeDto> dialCodeMapByCode, ZoneId timeZone) {
        if (dailyPrice.isEmpty()) {
            throw new IllegalArgumentException("Price validation error: dailyPrice is empty");
        }

        for (MessageAnalyticsDataPoint dataPoint : messageAnalytics) {
            LocalDate dataPointDate = dataPoint.start().atZone(timeZone).toLocalDate();
            DialCodeDto dialCodeDto = dialCodeMapByCode.get(dataPoint.country());

            if (dialCodeDto == null) {
                throw new CountryNotFoundException(dataPoint.country());
            }

            MessageCategoryPriceMap messagePriceMap = dailyPrice.get().getPriceMap(dataPointDate, new Country(Integer.parseInt(dialCodeDto.dialCode())));
            if (messagePriceMap == null || (messagePriceMap.defaultPrice() == null
                    && (messagePriceMap.tiers() == null || messagePriceMap.tiers().isEmpty()))) {
                throw new PriceNotFoundException(dataPointDate, dialCodeDto);
            }

        }
        return true;
    }


}
