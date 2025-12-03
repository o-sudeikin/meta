package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

public record WhatsAppMessagingAnalyticsResponse(WhatsAppMessagingAnalytics analytics) {

    public record WhatsAppMessagingAnalytics(
            List<String> phoneNumbers,
            List<String> countryCodes,
            WhatsAppMessagingAnalyticsGranularity granularity,
            List<WhatsAppMessagingAnalyticsDataPoint> dataPoints) {
    }

    public record WhatsAppMessagingAnalyticsDataPoint(
            Instant start,
            Instant end,
            @JsonProperty("sent") int sentCount,
            @JsonProperty("delivered") int deliveredCount) {
    }
}
