package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

/**
 * Deprecated since meta introduced new pricing analytics. Use  {@link WhatsAppMessageAnalyticsResponse} instead
 */
@Deprecated(forRemoval = true)
public record WhatsAppConversationAnalyticsResponse(WhatsAppConversationAnalytics conversationAnalytics) {

    @Deprecated
    public record WhatsAppConversationAnalytics(List<WhatsAppConversationAnalyticsData> data) {
    }

    @Deprecated
    public record WhatsAppConversationAnalyticsData(List<WhatsAppConversationAnalyticsDataPoint> dataPoints) {
    }

    @Deprecated
    public record WhatsAppConversationAnalyticsDataPoint(
            Instant start,
            Instant end,
            @JsonProperty("conversation") int conversationCount,
            String phoneNumber,
            String country,
            WhatsAppConversationType conversationType,
            @JsonProperty("conversation_category") String conversationCategory,
            double cost) {
    }
}
