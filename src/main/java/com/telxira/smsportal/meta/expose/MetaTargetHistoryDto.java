package com.telxira.smsportal.meta.expose;

import com.telxira.smsportal.meta.core.model.MetaTarget;
import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

import static java.time.temporal.ChronoUnit.HOURS;

@Builder
public record MetaTargetHistoryDto(
        UUID id,
        String destination,
        Instant lastReceivedMessageAt,
        Instant customerServiceWindowEnd
) {

    private static final int CUSTOMER_SERVICE_WINDOW_DURATION_IN_HOURS = 24;

    public static MetaTargetHistoryDto from(MetaTarget target) {
        return MetaTargetHistoryDto.builder()
                .id(target.externalId())
                .destination(target.destination())
                .lastReceivedMessageAt(target.lastMessageReceivedDate())
                .customerServiceWindowEnd(
                        target.lastMessageReceivedDate() != null
                                ? target.lastMessageReceivedDate().plus(CUSTOMER_SERVICE_WINDOW_DURATION_IN_HOURS, HOURS)
                                : null
                )
                .build();
    }
}
