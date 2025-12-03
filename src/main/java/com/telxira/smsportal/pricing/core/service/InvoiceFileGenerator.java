package com.telxira.smsportal.pricing.core.service;

import com.telxira.smsportal.pricing.core.model.invoice.InvoiceData;
import reactor.core.publisher.Flux;

import java.nio.ByteBuffer;

public interface InvoiceFileGenerator {
    Flux<ByteBuffer> generateInvoiceFile(InvoiceData invoiceData);
}
