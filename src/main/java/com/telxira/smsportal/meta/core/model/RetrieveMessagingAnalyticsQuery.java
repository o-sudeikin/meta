package com.telxira.smsportal.meta.core.model;

import java.time.Instant;

public record RetrieveMessagingAnalyticsQuery(
        String businessAccountId, MessagingAnalyticsGranularity granularity, Instant start, Instant end) {
}
