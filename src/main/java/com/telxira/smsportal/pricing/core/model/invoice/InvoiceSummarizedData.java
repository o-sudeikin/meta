package com.telxira.smsportal.pricing.core.model.invoice;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class InvoiceSummarizedData extends InvoiceData {
    private BigDecimal netAmount;
    private BigDecimal grossAmount;
    private BigDecimal taxAmount;

    public InvoiceSummarizedData() {
        super();
        this.setType(InvoiceDataType.SUMMARIZED);
    }
}
