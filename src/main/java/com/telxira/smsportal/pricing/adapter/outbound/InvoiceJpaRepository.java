package com.telxira.smsportal.pricing.adapter.outbound;

import com.telxira.smsportal.pricing.core.model.invoice.Invoice;
import com.telxira.smsportal.pricing.core.model.invoice.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
interface InvoiceJpaRepository extends JpaRepository<Invoice, String> {

    Invoice findFirstByInvoiceNumberContainsOrderByInvoiceNumberDesc(String idPattern);

    List<Invoice> findAllByBusinessAccountIdAndDeleted(String businessAccountId, boolean deleted);

    List<Invoice> findAllByStatusAndDeleted(InvoiceStatus status, boolean deleted);
}
