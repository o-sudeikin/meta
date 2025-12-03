package com.telxira.smsportal.pricing.core.port.outbound;

import com.telxira.smsportal.pricing.core.vo.InvoiceDataForCustomer;

public interface InvoiceToCustomerSender {
    void sendInvoiceToCustomer(InvoiceDataForCustomer invoiceDataForCustomer);
}
