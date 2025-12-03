package com.telxira.smsportal.meta.core.model.balance;

import java.time.LocalDate;
import java.util.Map;

public record MessageDataStatistics(Map<LocalDate, MessageDailyData> dailyStats) {
}
