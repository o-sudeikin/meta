package com.telxira.smsportal.pricing.adapter.outbound;

import com.telxira.smsportal.pricing.core.model.invoice.Invoice;
import com.telxira.smsportal.pricing.core.model.invoice.InvoiceStatus;
import com.telxira.smsportal.pricing.core.port.outbound.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class InvoiceJpaRepositoryAdapter implements InvoiceRepository {
    private final InvoiceJpaRepository invoiceJpaRepository;

    @Override
    public Invoice save(Invoice invoice) {
        return invoiceJpaRepository.save(invoice);
    }

    @Override
    public Optional<Invoice> findById(String id) {
        return invoiceJpaRepository.findById(id);
    }

    @Override
    public Invoice findLastByIdPattern(String idPattern) {
        return invoiceJpaRepository.findFirstByInvoiceNumberContainsOrderByInvoiceNumberDesc(idPattern);
    }

    @Override
    public List<Invoice> findByBusinessAccount(String businessAccountId, boolean deleted) {
        return invoiceJpaRepository.findAllByBusinessAccountIdAndDeleted(businessAccountId, deleted);
    }

    @Override
    public List<Invoice> findAllToSend() {
        return invoiceJpaRepository.findAllByStatusAndDeleted(InvoiceStatus.OPEN, false);
    }

}
