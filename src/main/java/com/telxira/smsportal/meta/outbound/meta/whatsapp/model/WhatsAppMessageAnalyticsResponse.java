package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record WhatsAppMessageAnalyticsResponse(WhatsAppMessageAnalytics pricingAnalytics) {

    public record WhatsAppMessageAnalytics(List<WhatsAppMessageAnalyticsData> data) {
    }

    public record WhatsAppMessageAnalyticsData(List<WhatsAppMessageAnalyticsDataPoint> dataPoints) {
    }

    public record WhatsAppMessageAnalyticsDataPoint(
            Instant start,
            Instant end,
            String phoneNumber,
            String country,
            String tier,
            WhatsAppPricingType pricingType,
            WhatsAppPricingCategory pricingCategory,
            Long volume,
            BigDecimal cost
    ) {
    }
}
