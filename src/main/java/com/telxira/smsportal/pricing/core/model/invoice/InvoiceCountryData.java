package com.telxira.smsportal.pricing.core.model.invoice;

import com.telxira.smsportal.pricing.core.model.MessageCategory;
import com.telxira.smsportal.pricing.core.model.PricingTierCategory;

import java.util.List;
import java.util.Map;

public record InvoiceCountryData(
        Map<MessageCategory, List<InvoiceMessageCategoryData>> defaultCategoryData,
        Map<PricingTierCategory, Map<String, List<InvoiceMessageCategoryData>>> tierData
) {
}
