package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.pricing.core.model.invoice.Invoice;
import com.telxira.smsportal.pricing.core.model.invoice.InvoiceDataMessage;
import com.telxira.smsportal.pricing.core.port.outbound.InvoiceRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class InvoiceDateCalculateUseCase {
    private final InvoiceRepository invoiceRepository;

    LocalDate calculateStartDate(String businessAccountId, InvoiceDataMessage message) {
        return this.isFirstInvoice(businessAccountId)
                ? message.customerStartDate()
                : this.getLastInvoice(businessAccountId)
                .orElseThrow(() -> new EntityNotFoundException("Can't find last invoice for customer " + message.customerUuid()))
                .getPeriodTo().plusDays(1);
    }

    LocalDate calculateEndDate(LocalDate startDate, InvoiceDataMessage message) {
        return startDate.with(TemporalAdjusters.firstDayOfMonth())
                .plusMonths(message.customerBillingInterval())
                .minusDays(1);
    }

    private boolean isFirstInvoice(String businessAccountId) {
        return invoiceRepository.findByBusinessAccount(businessAccountId, false).isEmpty();
    }

    private Optional<Invoice> getLastInvoice(String businessAccountId) {
        return invoiceRepository.findByBusinessAccount(businessAccountId, false).stream()
                .filter(invoice -> invoice.getPeriodTo() != null)
                .max(Comparator.comparing(Invoice::getPeriodTo));
    }
}
