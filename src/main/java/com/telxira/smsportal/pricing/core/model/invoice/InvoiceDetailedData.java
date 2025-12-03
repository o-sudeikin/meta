package com.telxira.smsportal.pricing.core.model.invoice;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class InvoiceDetailedData extends InvoiceData {
    private Map<String, InvoiceBusinessNumberData> businessPhoneNumbers;

    public InvoiceDetailedData() {
        super();
        this.setType(InvoiceDataType.DETAILED);
    }
}
