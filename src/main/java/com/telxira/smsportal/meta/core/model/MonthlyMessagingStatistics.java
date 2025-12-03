package com.telxira.smsportal.meta.core.model;

import java.time.Month;
import java.util.Map;

/**
 * Deprecated since Meta introduced new pricing analytics. Use {@link MonthlyMessagesStatistics} instead
 */
@Deprecated(forRemoval = true)
public record MonthlyMessagingStatistics(Map<Month, GroupedConversationAnalytics> messagingStatistics) {
}
