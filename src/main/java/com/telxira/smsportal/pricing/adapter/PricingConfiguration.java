package com.telxira.smsportal.pricing.adapter;

import com.telxira.smsportal.pricing.core.model.invoice.InvoiceDataType;
import com.telxira.smsportal.pricing.core.service.InvoiceFileGenerator;
import com.telxira.smsportal.pricing.core.service.InvoiceXlsxGenerator;
import com.telxira.smsportal.pricing.core.service.pdfgeneration.InvoicePdfGenerator;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.config.TopicBuilder;

import java.util.Map;

import static com.telxira.smsportal.meta.outbound.messaging.kafka.KafkaConstants.INVOICE_DATA_SEND_TO_CUSTOMER_TOPIC;

@Configuration
@Profile("!test")
public class PricingConfiguration {
    @Value("${kafka.topic.partitions}")
    private Integer partitionsTopic;

    @Bean
    Map<InvoiceDataType, InvoiceFileGenerator> fileGenerators() {
        return Map.of(
                InvoiceDataType.SUMMARIZED, new InvoicePdfGenerator(),
                InvoiceDataType.DETAILED, new InvoiceXlsxGenerator()
        );
    }

    @Bean
    public NewTopic invoiceDataTopic() {
        return TopicBuilder.name(INVOICE_DATA_SEND_TO_CUSTOMER_TOPIC)
                .partitions(partitionsTopic)
                .build();
    }

}
