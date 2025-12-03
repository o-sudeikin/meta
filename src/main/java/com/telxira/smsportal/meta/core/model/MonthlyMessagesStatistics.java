package com.telxira.smsportal.meta.core.model;

import java.time.Month;
import java.util.Map;

public record MonthlyMessagesStatistics(Map<Month, GroupedMessageAnalytics> messagingStatistics) {
}
