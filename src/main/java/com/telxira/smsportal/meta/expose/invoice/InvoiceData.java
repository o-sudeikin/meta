package com.telxira.smsportal.meta.expose.invoice;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class InvoiceData {

    private BigDecimal whatsappMonthlyFee;
    private long whatsappConversationSum;
    private BigDecimal whatsappConversationFee;
    private List<InvoiceDetailsData> whatsappInvoiceDetailsForExcelDTOList;
}