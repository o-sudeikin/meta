package com.telxira.smsportal.pricing.core.port.outbound;

import com.telxira.smsportal.pricing.core.model.invoice.Invoice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface InvoiceRepository {
    Invoice save(Invoice invoice);

    Optional<Invoice> findById(String id);

    Invoice findLastByIdPattern(String idPattern);

    List<Invoice> findByBusinessAccount(String businessAccountId, boolean deleted);

    List<Invoice> findAllToSend();

}
