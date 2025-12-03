package com.telxira.smsportal.pricing.adapter.inbound.internal;

import com.telxira.smsportal.pricing.core.model.invoice.Invoice;
import com.telxira.smsportal.pricing.core.model.invoice.InvoiceStatus;
import com.telxira.smsportal.pricing.core.port.outbound.InvoiceRepository;
import com.telxira.smsportal.pricing.core.usecase.InvoiceSendToCustomerUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Component
@Profile("!test")
@RequiredArgsConstructor
public class InvoiceDataSendScheduler {
    private final InvoiceRepository invoiceRepository;
    private final InvoiceSendToCustomerUseCase sendUseCase;

    @Transactional
    @Scheduled(cron = "${invoice.send.cron}")
    @SchedulerLock(name = "send-invoice-data", lockAtLeastFor = "PT30S", lockAtMostFor = "PT5M")
    public void findAndSendAvailableInvoices() {
        List<Invoice> allToSend = invoiceRepository.findAllToSend();

        allToSend.forEach(invoice -> {
            try {
                sendUseCase.prepareAndSendToCustomer(invoice)
                        .subscribe();
                invoice.setStatus(InvoiceStatus.SENT);
            } catch (Exception e) {
                log.error("Error while sending invoice data to customer: {}", e.getMessage());
                invoice.setStatus(InvoiceStatus.ERROR);
                invoice.setErrors(e.getMessage());
            }
            invoiceRepository.save(invoice);
        });

    }

}
