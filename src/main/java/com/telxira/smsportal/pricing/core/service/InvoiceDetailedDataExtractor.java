package com.telxira.smsportal.pricing.core.service;

import com.telxira.smsportal.pricing.core.model.MessageCategory;
import com.telxira.smsportal.pricing.core.model.MessageDailyPricedDataPoint;
import com.telxira.smsportal.pricing.core.model.PricingTierCategory;
import com.telxira.smsportal.pricing.core.model.invoice.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class InvoiceDetailedDataExtractor implements InvoiceDataExtractor {
    @Value("${invoice.service.name}")
    private String serviceName;

    @Override
    public InvoiceData extractInvoiceData(List<AnalyticsForInvoice> analyticsForInvoiceList, InvoiceDataMessage invoiceInfo, String invoiceNumber,
                                          String businessAccountId) {

        Map<String, InvoiceBusinessNumberData> businessPhoneNumberMap = new HashMap<>();
        for (AnalyticsForInvoice analyticsForInvoice : analyticsForInvoiceList) {
            Map<String, List<MessageDailyPricedDataPoint>> byCountry = analyticsForInvoice.dataPoints().stream()
                    .collect(Collectors.groupingBy(messageDailyPricedDataPoint -> messageDailyPricedDataPoint.dialCode().countryName()));

            Map<String, InvoiceCountryData> countryData = new HashMap<>();
            for (Map.Entry<String, List<MessageDailyPricedDataPoint>> entry : byCountry.entrySet()) {
                Map<MessageCategory, List<MessageDailyPricedDataPoint>> byDefaultCategory = entry.getValue().stream()
                        .filter(dataPoint -> dataPoint.defaultCategory() != null)
                        .collect(Collectors.groupingBy(MessageDailyPricedDataPoint::defaultCategory));
                Map<MessageCategory, List<InvoiceMessageCategoryData>> defaultCategoryMap = buildDefaultPricedataMap(byDefaultCategory);

                Map<PricingTierCategory, List<MessageDailyPricedDataPoint>> byTierCategory = entry.getValue().stream()
                        .filter(dataPoint -> dataPoint.tierCategory() != null)
                        .collect(Collectors.groupingBy(MessageDailyPricedDataPoint::tierCategory));

                Map<PricingTierCategory, Map<String, List<InvoiceMessageCategoryData>>> tierCategoryMap = buildTierDataMap(byTierCategory);

                countryData.put(entry.getKey(), new InvoiceCountryData(defaultCategoryMap, tierCategoryMap));
            }

            businessPhoneNumberMap.put(analyticsForInvoice.businessPhoneNumber(), new InvoiceBusinessNumberData(countryData));
        }

        InvoiceDetailedData result = new InvoiceDetailedData();
        result.setInvoiceInfo(invoiceInfo);
        result.setInvoiceNumber(invoiceNumber);
        result.setServiceName(serviceName);
        result.setBusinessPhoneNumbers(businessPhoneNumberMap);
        result.setBusinessAccountId(businessAccountId);
        return result;
    }

    private Map<MessageCategory, List<InvoiceMessageCategoryData>> buildDefaultPricedataMap(Map<MessageCategory, List<MessageDailyPricedDataPoint>> byDefaultCategory) {
        Map<MessageCategory, List<InvoiceMessageCategoryData>> defaultCategoryMap = new HashMap<>();
        for (Map.Entry<MessageCategory, List<MessageDailyPricedDataPoint>> defaultCategoryEntry : byDefaultCategory.entrySet()) {
            Map<BigDecimal, List<MessageDailyPricedDataPoint>> byRate = defaultCategoryEntry.getValue().stream()
                    .collect(Collectors.groupingBy(MessageDailyPricedDataPoint::price));

            List<InvoiceMessageCategoryData> categoryData = mapToInvoiceMessageCategoryData(byRate);
            defaultCategoryMap.put(defaultCategoryEntry.getKey(), categoryData);
        }
        return defaultCategoryMap;
    }


    private Map<PricingTierCategory, Map<String, List<InvoiceMessageCategoryData>>> buildTierDataMap(Map<PricingTierCategory, List<MessageDailyPricedDataPoint>> byTierCategory) {
        Map<PricingTierCategory, Map<String, List<InvoiceMessageCategoryData>>> tierData = new HashMap<>();
        for (Map.Entry<PricingTierCategory, List<MessageDailyPricedDataPoint>> tierEntry : byTierCategory.entrySet()) {
            Map<String, List<MessageDailyPricedDataPoint>> byTierName = tierEntry.getValue().stream()
                    .collect(Collectors.groupingBy(MessageDailyPricedDataPoint::tierName));

            Map<String, List<InvoiceMessageCategoryData>> perTierNameData = new HashMap<>();
            for (Map.Entry<String, List<MessageDailyPricedDataPoint>> tierNameEntry : byTierName.entrySet()) {
                Map<BigDecimal, List<MessageDailyPricedDataPoint>> byRate = tierNameEntry.getValue().stream()
                        .collect(Collectors.groupingBy(MessageDailyPricedDataPoint::price));

                List<InvoiceMessageCategoryData> categoryData = mapToInvoiceMessageCategoryData(byRate);
                perTierNameData.put(tierNameEntry.getKey(), categoryData);

            }
            tierData.put(tierEntry.getKey(), perTierNameData);
        }
        return tierData;
    }

    private List<InvoiceMessageCategoryData> mapToInvoiceMessageCategoryData(Map<BigDecimal, List<MessageDailyPricedDataPoint>> byRate) {
        List<InvoiceMessageCategoryData> categoryData = new ArrayList<>();
        for (Map.Entry<BigDecimal, List<MessageDailyPricedDataPoint>> rateEntry : byRate.entrySet()) {
            Optional<LocalDate> fromOpt = rateEntry.getValue().stream()
                    .map(MessageDailyPricedDataPoint::date)
                    .min(LocalDate::compareTo);
            Optional<LocalDate> toOpt = rateEntry.getValue().stream()
                    .map(MessageDailyPricedDataPoint::date)
                    .max(LocalDate::compareTo);

            long totalVolume = rateEntry.getValue().stream()
                    .mapToLong(MessageDailyPricedDataPoint::volume)
                    .sum();
            BigDecimal totalCost = rateEntry.getKey().multiply(BigDecimal.valueOf(totalVolume));
            categoryData.add(new InvoiceMessageCategoryData(fromOpt.get(), toOpt.get(), rateEntry.getKey(), totalVolume, totalCost));
        }
        return categoryData;
    }

}
