package com.telxira.smsportal.meta.core.model;

public record GroupedMessageAnalytics(
        long paidMessageCount, long freeMessageCount, long messageCount
) {
}
