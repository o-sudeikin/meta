package com.telxira.smsportal.pricing.adapter.meassaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.pricing.core.model.invoice.InvoiceDataMessage;
import com.telxira.smsportal.pricing.core.usecase.InvoiceGenerateUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

import static com.telxira.smsportal.meta.outbound.messaging.kafka.KafkaConstants.INVOICE_DATA_CONSUMER_GROUP;
import static com.telxira.smsportal.meta.outbound.messaging.kafka.KafkaConstants.INVOICE_DATA_TOPIC;

@Slf4j
@Service
@RequiredArgsConstructor
public class InvoiceDataEventListener {

    private final ObjectMapper objectMapper;
    private final InvoiceGenerateUseCase invoiceGenerateUseCase;

    @KafkaListener(topics = INVOICE_DATA_TOPIC, groupId = INVOICE_DATA_CONSUMER_GROUP)
    public void handleKafkaMessageStatus(String event) throws JsonProcessingException {
        InvoiceDataMessage invoiceDataMessage = objectMapper.readValue(event, InvoiceDataMessage.class);
        CompletableFuture.runAsync(() -> invoiceGenerateUseCase.generateInvoice(invoiceDataMessage));
    }
}
