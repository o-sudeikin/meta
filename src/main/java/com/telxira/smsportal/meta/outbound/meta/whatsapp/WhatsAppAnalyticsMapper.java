package com.telxira.smsportal.meta.outbound.meta.whatsapp;

import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppConversationAnalyticsResponse;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppConversationAnalyticsResponse.WhatsAppConversationAnalyticsDataPoint;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMessagingAnalyticsResponse;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMessagingAnalyticsResponse.WhatsAppMessagingAnalyticsDataPoint;
import org.springframework.stereotype.Component;

import java.util.List;

import static org.apache.commons.collections4.CollectionUtils.isEmpty;

/**
 * Deprecated since Meta introduced new pricing analytics. Use {@link WhatsAppMessagesAnalyticsMapper} instead
 */
@Deprecated(forRemoval = true)
@Component
class WhatsAppAnalyticsMapper {

    ConversationAnalytics map(WhatsAppConversationAnalyticsResponse source) {
        if (source == null || source.conversationAnalytics() == null || isEmpty(source.conversationAnalytics().data())) {
            return new ConversationAnalytics(List.of());
        }

        var conversationAnalyticsDataPoints = source.conversationAnalytics().data().get(0).dataPoints();

        return new ConversationAnalytics(conversationAnalyticsDataPoints.stream()
                .map(WhatsAppAnalyticsMapper::mapDataPoint)
                .toList());
    }

    private static ConversationAnalyticsDataPoint mapDataPoint(WhatsAppConversationAnalyticsDataPoint source) {
        return new ConversationAnalyticsDataPoint(
                source.start(),
                source.end(),
                source.conversationCount(),
                ConversationType.valueOf(source.conversationType().name()),
                source.country(),
                source.cost(),
                source.conversationCategory());
    }

    MessagingAnalytics map(WhatsAppMessagingAnalyticsResponse source) {
        if (source == null || source.analytics() == null) {
            return null;
        }

        return new MessagingAnalytics(
                source.analytics().phoneNumbers(),
                source.analytics().countryCodes(),
                MessagingAnalyticsGranularity.valueOf(source.analytics().granularity().name()),
                source.analytics().dataPoints() == null
                        ? List.of()
                        : source.analytics().dataPoints().stream().map(WhatsAppAnalyticsMapper::mapDataPoint).toList());
    }

    private static MessagingAnalyticsDataPoint mapDataPoint(WhatsAppMessagingAnalyticsDataPoint source) {
        return new MessagingAnalyticsDataPoint(
                source.start(), source.end(), source.sentCount(), source.deliveredCount());
    }
}
