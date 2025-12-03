package com.telxira.smsportal.meta.core.model.balance;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.util.Map;

/**
 * Deprecated since Meta introduced new pricing analytics. Use {@link MessageDataStatistics} instead
 */
@Deprecated(forRemoval = true)
@Data
@AllArgsConstructor
public class ConversationDataStatistics {
    private Map<LocalDate, DailyData> dailyStats;
}

