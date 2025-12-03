package com.telxira.smsportal.pricing.core.model.invoice;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum InvoiceStatus {
    DRAFT(false, false),
    OPEN(true, true),
    PAID(true, false),
    UNPAID(true, false),
    OVERDUE(true, false),
    IN_PROGRESS(false, false),
    ERROR(false, false),
    SENT(true, false),
    NOT_SENT(true, false),
    DELETED(true, false);

    private final boolean availableForUser;
    private final boolean isAllowedToSendByEmail;
}
