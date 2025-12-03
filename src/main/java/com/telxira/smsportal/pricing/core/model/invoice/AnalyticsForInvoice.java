package com.telxira.smsportal.pricing.core.model.invoice;

import com.telxira.smsportal.pricing.core.model.MessageDailyPricedDataPoint;

import java.util.List;

public record AnalyticsForInvoice(
        String businessPhoneNumber,
        List<MessageDailyPricedDataPoint> dataPoints
) {
}
