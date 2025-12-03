package com.telxira.smsportal.pricing.adapter.outbound;

import com.telxira.smsportal.pricing.core.port.outbound.InvoiceToCustomerSender;
import com.telxira.smsportal.pricing.core.vo.InvoiceDataForCustomer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Slf4j
@Profile("test")
@Component
public class DummyInvoiceToCustomerSender implements InvoiceToCustomerSender {
    @Override
    public void sendInvoiceToCustomer(InvoiceDataForCustomer invoiceDataForCustomer) {
        log.info("Sending dummy invoice to customer: {}", invoiceDataForCustomer);
    }
}
