package com.telxira.smsportal.pricing.adapter.outbound;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.outbound.messaging.kafka.KafkaConstants;
import com.telxira.smsportal.pricing.core.port.outbound.InvoiceToCustomerSender;
import com.telxira.smsportal.pricing.core.vo.InvoiceDataForCustomer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("!test")
@RequiredArgsConstructor
public class InvoiceToCustomerKafkaSender implements InvoiceToCustomerSender {
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public void sendInvoiceToCustomer(InvoiceDataForCustomer invoiceDataForCustomer) {
        try {
            String json = objectMapper.writeValueAsString(invoiceDataForCustomer);
            kafkaTemplate.send(KafkaConstants.INVOICE_DATA_SEND_TO_CUSTOMER_TOPIC, json);
        } catch (Exception e) {
            log.error("Can't send invoice data for customer to Kafka: {}", e.getMessage());
        }
    }
}
