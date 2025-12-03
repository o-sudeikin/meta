package com.telxira.smsportal.pricing.adapter.inbound.rest;

import com.telxira.smsportal.pricing.adapter.inbound.rest.validation.PricingTierUniquePerCategory;
import com.telxira.smsportal.pricing.core.model.MessageCategoryDefaultPrice;
import com.telxira.smsportal.pricing.core.model.PricingSchedule;
import com.telxira.smsportal.pricing.core.model.PricingTierCategory;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

record UpdatePriceRequest(
        MessageCategoryDefaultPrice price,
        PricingSchedule schedule,
        @PricingTierUniquePerCategory Map<PricingTierCategory, List<@Valid PricingTierRequest>> tiers,
        String updateReason) {
}
