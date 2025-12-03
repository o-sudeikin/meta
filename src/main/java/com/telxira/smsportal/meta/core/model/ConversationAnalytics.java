package com.telxira.smsportal.meta.core.model;

import java.util.List;

/**
 * Deprecated since Meta introduced new pricing analytics. Use {@link PricingAnalytics} instead
 */
@Deprecated(forRemoval = true)
public record ConversationAnalytics(List<ConversationAnalyticsDataPoint> dataPoints) {
}
