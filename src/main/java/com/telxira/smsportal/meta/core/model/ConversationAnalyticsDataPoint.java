package com.telxira.smsportal.meta.core.model;

import java.time.Instant;

/**
 * Deprecated since meta introduced new pricing analytics. Use {@link MessageAnalyticsDataPoint} instead
 */
@Deprecated(forRemoval = true)
public record ConversationAnalyticsDataPoint(
        Instant start,
        Instant end,
        int conversationCount,
        ConversationType conversationType,
        String country,
        double cost,
        String conversationCategory) {
}
