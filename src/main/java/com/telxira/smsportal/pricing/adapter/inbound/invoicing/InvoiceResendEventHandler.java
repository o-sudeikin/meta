package com.telxira.smsportal.pricing.adapter.inbound.invoicing;

import com.telxira.smsportal.pricing.core.model.invoice.InvoiceStatus;
import com.telxira.smsportal.pricing.core.port.outbound.InvoiceRepository;
import com.telxira.smsportal.pricing.core.usecase.InvoiceSendToCustomerUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class InvoiceResendEventHandler {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceSendToCustomerUseCase sendUseCase;

    @EventListener
    public void handleInvoiceResend(InvoiceResendEvent event) {
        try {
            sendUseCase.prepareAndSendToCustomer(event.invoice()).subscribe();
            event.invoice().setStatus(InvoiceStatus.SENT);
        } catch (Exception e) {
            log.error("Error while resending invoice to customer: {}", e.getMessage());
            event.invoice().setStatus(InvoiceStatus.ERROR);
            event.invoice().setErrors(e.getMessage());
        }
        invoiceRepository.save(event.invoice());
    }
}

