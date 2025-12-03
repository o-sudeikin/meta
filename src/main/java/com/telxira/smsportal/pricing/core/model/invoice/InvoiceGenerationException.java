package com.telxira.smsportal.pricing.core.model.invoice;

public class InvoiceGenerationException extends RuntimeException {
    public InvoiceGenerationException(String reason) {
        super("Can't generate invoice: " + reason);
    }
}
