package com.telxira.smsportal.pricing.core.service;

import com.telxira.smsportal.meta.core.model.ConversationAnalyticsDataPoint;
import com.telxira.smsportal.meta.core.model.balance.CategoryData;
import com.telxira.smsportal.meta.core.model.balance.ConversationDataStatistics;
import com.telxira.smsportal.meta.core.model.balance.CountryData;
import com.telxira.smsportal.meta.core.model.balance.DailyData;
import com.telxira.smsportal.meta.expose.ConversationCategory;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.DialCodeDto;
import com.telxira.smsportal.pricing.core.model.*;
import com.telxira.smsportal.pricing.core.usecase.MergeAndMapStatisticUseCase;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

/**
 * Deprecated since Meta introduced new pricing analytics. Use {@link MergeAndMapStatisticUseCase} instead
 */
@Deprecated(forRemoval = true)
@Service
public class MetaStatisticPricingService {

    public List<SimpleDataPointWithCost> merge(List<ConversationAnalyticsDataPoint> conversationAnalytics, Optional<DailyPrices> dailyPrices, Map<String, DialCodeDto> dialCodeMapByCode) {
        List<SimpleDataPointWithCost> result = new ArrayList<>();
        if (conversationAnalytics == null) {
            return result;
        }

        validatePriceExistForDataFromConversationAnaytics(conversationAnalytics, dailyPrices, dialCodeMapByCode);

        for (ConversationAnalyticsDataPoint dataPoint : conversationAnalytics) {
            LocalDate dataPointDate = dataPoint.start().atZone(ZoneId.of("Europe/Zurich")).toLocalDate();
            DialCodeDto dialCodeDto = dialCodeMapByCode.get(dataPoint.country());
            ConversationCategoryPrice conversationCategoryPrice = dailyPrices.get().getPrice(dataPointDate, new Country(Integer.parseInt(dialCodeDto.dialCode())));
            result.add(new SimpleDataPointWithCost(
                    dataPoint.start().atZone(ZoneId.of("Europe/Zurich")).toLocalDate(),
                    dataPoint.conversationCount(),
                    ConversationCategory.valueOf(dataPoint.conversationCategory()),
                    dialCodeDto,
                    conversationCategoryPrice.getCategoryPrice(dataPoint.conversationCategory())
            ));
        }
        return result;
    }

    public ConversationDataStatistics mapDailyStatistics(List<SimpleDataPointWithCost> simpleDataWithPriceList, Instant start, Instant end) {
        LocalDate startDate = start.atZone(ZoneId.of("Europe/Zurich")).toLocalDate();
        LocalDate endDate = end.atZone(ZoneId.of("Europe/Zurich")).toLocalDate();
        ConversationDataStatistics result = createEmptyDailyStats(startDate, endDate);
        for (SimpleDataPointWithCost simpleDataPointWithCost : simpleDataWithPriceList) {
            DailyData dailyData = result.getDailyStats().get(simpleDataPointWithCost.date());
            if (dailyData == null) {
                CategoryData categoryData = new CategoryData(simpleDataPointWithCost.count(), simpleDataPointWithCost.price());
                Map<ConversationCategory, CategoryData> categoryMap = new HashMap<>();
                categoryMap.put(simpleDataPointWithCost.category(), categoryData);
                CountryData countryData = new CountryData(categoryMap);
                Map<String, CountryData> countryMap = new HashMap<>();
                countryMap.put(simpleDataPointWithCost.dialCode().countryCode(), countryData);
                dailyData = new DailyData(countryMap);
                result.getDailyStats().put(simpleDataPointWithCost.date(), dailyData);
            } else {
                Map<String, CountryData> countries = dailyData.countries();
                if (countries.containsKey(simpleDataPointWithCost.dialCode().countryCode())) {
                    CountryData countryData = countries.get(simpleDataPointWithCost.dialCode().countryCode());
                    Map<ConversationCategory, CategoryData> categories = countryData.categories();
                    if (categories.get(simpleDataPointWithCost.category()) == null) {
                        CategoryData categoryData = new CategoryData(simpleDataPointWithCost.count(), simpleDataPointWithCost.price());
                        categories.put(simpleDataPointWithCost.category(), categoryData);
                    }
                } else {
                    CategoryData categoryData = new CategoryData(simpleDataPointWithCost.count(), simpleDataPointWithCost.price());
                    Map<ConversationCategory, CategoryData> categoryMap = new HashMap<>();
                    categoryMap.put(simpleDataPointWithCost.category(), categoryData);
                    CountryData countryData = new CountryData(categoryMap);
                    countries.put(simpleDataPointWithCost.dialCode().countryCode(), countryData);
                }
            }
        }
        return result;
    }

    private static ConversationDataStatistics createEmptyDailyStats(LocalDate startDate, LocalDate endDate) {
        ConversationDataStatistics result = new ConversationDataStatistics(new HashMap<>());
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            result.getDailyStats().put(date, null);
        }
        return result;
    }

    private static void validatePriceExistForDataFromConversationAnaytics(List<ConversationAnalyticsDataPoint> conversationAnalytics, Optional<DailyPrices> dailyPrices, Map<String, DialCodeDto> dialCodeMapByCode) {
        if (dailyPrices.isEmpty()) {
            throw new IllegalStateException();
        }
        for (ConversationAnalyticsDataPoint dataPoint : conversationAnalytics) {
            LocalDate dataPointDate = dataPoint.start().atZone(ZoneId.of("Europe/Zurich")).toLocalDate();
            DialCodeDto dialCodeDto = dialCodeMapByCode.get(dataPoint.country());
            if (dialCodeDto == null) {
                throw new CountryNotFoundException(dataPoint.country());
            }
            ConversationCategoryPrice conversationCategoryPrice = dailyPrices.get().getPrice(dataPointDate, new Country(Integer.parseInt(dialCodeDto.dialCode())));
            if (conversationCategoryPrice == null) {
                throw new PriceNotFoundException(dataPointDate, dialCodeDto);
            }
        }
    }


}
