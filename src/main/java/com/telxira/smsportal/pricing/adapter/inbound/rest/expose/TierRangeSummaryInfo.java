package com.telxira.smsportal.pricing.adapter.inbound.rest.expose;

import com.telxira.smsportal.pricing.core.model.TiersSchedule;

import java.util.List;
import java.util.Map;

public record TierRangeSummaryInfo(
        Map<Integer, List<Element>> countries
) {
    public record Element(
            TierRangeStatus status,
            TiersSchedule schedule
    ) {

    }
}
