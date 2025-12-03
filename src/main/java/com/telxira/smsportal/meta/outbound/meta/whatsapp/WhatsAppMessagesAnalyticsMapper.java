package com.telxira.smsportal.meta.outbound.meta.whatsapp;

import com.telxira.smsportal.meta.core.model.PricingAnalytics;
import com.telxira.smsportal.meta.core.model.MessageAnalyticsDataPoint;
import com.telxira.smsportal.pricing.core.model.MessageCategory;
import com.telxira.smsportal.meta.core.model.PricingType;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMessageAnalyticsResponse;
import org.springframework.stereotype.Component;

import java.util.Collections;

import static org.apache.commons.collections4.CollectionUtils.isEmpty;

@Component
class WhatsAppMessagesAnalyticsMapper {
    PricingAnalytics map(WhatsAppMessageAnalyticsResponse source) {
        if (source == null || source.pricingAnalytics() == null || isEmpty(source.pricingAnalytics().data())) {
            return new PricingAnalytics(Collections.emptyList());
        }

        var dataPoints = source.pricingAnalytics().data().get(0).dataPoints();

        return new PricingAnalytics(
                dataPoints.stream()
                        .map(WhatsAppMessagesAnalyticsMapper::mapDataPoint)
                        .toList());
    }

    private static MessageAnalyticsDataPoint mapDataPoint(WhatsAppMessageAnalyticsResponse.WhatsAppMessageAnalyticsDataPoint source) {
        final var pricingType = PricingType.from(source.pricingType().name());
        final var pricingCategory = MessageCategory.decode(source.pricingCategory().name());

        return new MessageAnalyticsDataPoint(
                source.start(),
                source.end(),
                source.phoneNumber(),
                source.country(),
                source.tier(),
                pricingType,
                pricingCategory,
                source.volume(),
                source.cost()
        );
    }
}
