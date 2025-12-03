package com.telxira.smsportal.meta.core.model;

import java.util.List;

public record MessagingAnalytics(
        List<String> phoneNumbers,
        List<String> countryCodes,
        MessagingAnalyticsGranularity granularity,
        List<MessagingAnalyticsDataPoint> dataPoints) {
}
