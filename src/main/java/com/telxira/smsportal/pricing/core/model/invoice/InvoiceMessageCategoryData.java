package com.telxira.smsportal.pricing.core.model.invoice;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InvoiceMessageCategoryData(
        LocalDate from,
        LocalDate to,
        BigDecimal rate,
        Long count,
        BigDecimal cost
) {
}
