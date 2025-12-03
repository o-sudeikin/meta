package com.telxira.smsportal.meta.core.model;

import java.time.Instant;

/**
 * Deprecated since Meta introduced new pricing analytics. Use {@link RetrievePricingAnalyticsQuery} instead
 */
@Deprecated(forRemoval = true)
public record RetrieveConversationAnalyticsQuery(
        String businessAccountId, AnalyticsGranularity granularity, Instant start, Instant end) {
}
