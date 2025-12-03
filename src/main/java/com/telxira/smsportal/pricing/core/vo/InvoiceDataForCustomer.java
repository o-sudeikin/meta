package com.telxira.smsportal.pricing.core.vo;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record InvoiceDataForCustomer(
        UUID customerUuid,
        String customerName,
        LocalDate dateFrom,
        LocalDate dateTo,
        String invoiceNumber,
        List<InvoiceFileData> files
) {
}
