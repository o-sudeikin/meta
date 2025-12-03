package com.telxira.smsportal.pricing.core.model.invoice;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public abstract class InvoiceData {
    private InvoiceDataMessage invoiceInfo;
    private String invoiceNumber;
    private String serviceName;
    private String businessAccountId;

    private InvoiceDataType type;
}
