package com.telxira.smsportal.pricing.adapter.inbound.rest;

import com.telxira.smsportal.pricing.adapter.inbound.rest.validation.PricingTierUniquePerCategory;
import com.telxira.smsportal.pricing.core.model.*;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

record SetupPricingRequest(
        List<Country> countries,
        MessageCategoryDefaultPrice price,
        @PricingTierUniquePerCategory Map<PricingTierCategory, List<@Valid PricingTierRequest>> tiers,
        PricingSchedule schedule) {
}
