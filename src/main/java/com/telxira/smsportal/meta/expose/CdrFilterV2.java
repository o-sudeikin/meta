package com.telxira.smsportal.meta.expose;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.Instant;
import java.util.Set;

public record CdrFilterV2(
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        Instant sendingTimeFrom,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        Instant sendingTimeTo,
        Set<String> senderIds,
        Set<String> destinations,
        Set<String> accounts,
        Set<StatusType> statuses,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        Instant lastStatusTimeFrom,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        Instant lastStatusTimeTo
) {
}
