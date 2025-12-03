package com.telxira.smsportal.meta.core.model;

import java.util.Map;

public record DailyMessagesStatistics(Map<Integer, GroupedMessageAnalytics> messagesStatistics) {
}
