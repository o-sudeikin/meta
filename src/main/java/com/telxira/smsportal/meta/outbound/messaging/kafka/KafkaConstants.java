package com.telxira.smsportal.meta.outbound.messaging.kafka;

import lombok.experimental.UtilityClass;

@UtilityClass
public class KafkaConstants {
    public static final String FALLBACK_WHATSAPP_STATUS_TOPIC = "fallback.status";

    public static final String INVOICE_DATA_CONSUMER_GROUP = "invoiceDataWhatsAppGroup";

    public static final String INVOICE_DATA_TOPIC = "invoice.data";
    public static final String INVOICE_DATA_SEND_TO_CUSTOMER_TOPIC = "invoice.data.send-to-customer";
}
