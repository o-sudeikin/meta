package com.telxira.smsportal.pricing.adapter.inbound.invoicing;

import com.telxira.smsportal.pricing.core.model.invoice.Invoice;

public record InvoiceResendEvent(Invoice invoice) {
}
