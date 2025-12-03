package com.telxira.smsportal.meta.core.model;

import java.time.Instant;

public record MessagingAnalyticsDataPoint(
        Instant start,
        Instant end,
        int sentCount,
        int deliveredCount) {
}
