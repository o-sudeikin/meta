package com.telxira.smsportal.pricing.core.service;

import com.telxira.smsportal.pricing.core.model.invoice.Invoice;
import com.telxira.smsportal.pricing.core.port.outbound.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Slf4j
@Component
@RequiredArgsConstructor
public class InvoiceNumberGenerator {
    private static final String INVOICE_PREFIX = "SWA";

    private final InvoiceRepository invoiceRepository;

    @Value("${invoice.number.short}")
    private Boolean useShortNumber;

    public String getNextInvoiceNumber(
            LocalDate invoiceDate, Integer customerId) {

        String year = useShortNumber ? invoiceDate.format(DateTimeFormatter.ofPattern("uu")) : String.valueOf(invoiceDate.getYear());
        String numberPattern = String.format("%s%02d", year, invoiceDate.getMonth().getValue());
        Invoice invoice = invoiceRepository.findLastByIdPattern(numberPattern);
        if (invoice == null) {
            return String.format(
                    useShortNumber ? "%s0001%03d%s%02d" : "%s0001-%03d-%s%02d",
                    INVOICE_PREFIX, customerId, year, invoiceDate.getMonth().getValue());
        } else {
            int next = Integer.parseInt(invoice.getInvoiceNumber().substring(3, 7));
            next++;
            return String.format(
                    useShortNumber ? "%s%04d%03d%s%02d" : "%s%04d-%03d-%s%02d",
                    INVOICE_PREFIX, next, customerId, year, invoiceDate.getMonth().getValue());
        }
    }
}
