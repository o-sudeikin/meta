package com.telxira.smsportal.meta.core.model;

import java.util.Map;

/**
 * Deprecated since Meta introduced new pricing analytics. Use {@link DailyMessagesStatistics} instead
 */
@Deprecated(forRemoval = true)
public record DailyMessagingStatistics(Map<Integer, GroupedConversationAnalytics> messagingStatistics) {
}
