package com.telxira.smsportal.meta.core.model;

import java.time.Instant;

public record RetrievePricingAnalyticsQuery(
        String businessAccountId, AnalyticsGranularity granularity, Instant start, Instant end
) {
}
