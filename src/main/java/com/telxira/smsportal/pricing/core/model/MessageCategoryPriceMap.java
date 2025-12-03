package com.telxira.smsportal.pricing.core.model;

import java.util.List;
import java.util.Map;

public record MessageCategoryPriceMap(
        MessageCategoryDefaultPrice defaultPrice,
        Map<PricingTierCategory, List<PricingTierWithRange>> tiers
) {
}
