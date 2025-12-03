package com.telxira.smsportal.pricing.core.service;

import com.telxira.smsportal.pricing.core.model.invoice.AnalyticsForInvoice;
import com.telxira.smsportal.pricing.core.model.invoice.InvoiceData;
import com.telxira.smsportal.pricing.core.model.invoice.InvoiceDataMessage;

import java.util.List;

public interface InvoiceDataExtractor {

    InvoiceData extractInvoiceData(List<AnalyticsForInvoice> analyticsForInvoiceList,
                                   InvoiceDataMessage invoiceInfo, String invoiceNumber, String businessAccountId);

}
