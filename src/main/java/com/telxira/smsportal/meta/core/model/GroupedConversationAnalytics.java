package com.telxira.smsportal.meta.core.model;

/**
 * Deprecated from 1 July 2025, use {@link GroupedMessageAnalytics} instead
 */
@Deprecated(forRemoval = true)
public record GroupedConversationAnalytics(
        int paidConversationCount, int freeConversationCount, long conversationCount) {
}
