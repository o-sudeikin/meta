package com.telxira.smsportal.pricing.core.service;

import com.telxira.smsportal.pricing.core.model.invoice.AnalyticsForInvoice;
import com.telxira.smsportal.pricing.core.model.invoice.InvoiceData;
import com.telxira.smsportal.pricing.core.model.invoice.InvoiceDataMessage;
import com.telxira.smsportal.pricing.core.model.invoice.InvoiceSummarizedData;
import com.telxira.smsportal.pricing.core.service.pdfgeneration.InvoiceRoundingService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.List;

@Component
public class InvoiceSummaryDataExtractor implements InvoiceDataExtractor {
    @Value("${invoice.service.name}")
    private String serviceName;

    @Override
    public InvoiceData extractInvoiceData(List<AnalyticsForInvoice> analyticsForInvoiceList,
                                          InvoiceDataMessage invoiceInfo,
                                          String invoiceNumber,
                                          String businessAccountId) {
        BigDecimal totalValue = analyticsForInvoiceList.stream()
                .flatMap(analyticsForInvoice -> analyticsForInvoice.dataPoints().stream())
                .map(dataPoint -> dataPoint.price().multiply(BigDecimal.valueOf(dataPoint.volume()), MathContext.DECIMAL32))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        totalValue = InvoiceRoundingService.roundAmount(totalValue, invoiceInfo.invoiceRounding());

        BigDecimal vatRate = invoiceInfo.customerVatRate()
                .divide(BigDecimal.valueOf(100), MathContext.DECIMAL32);

        BigDecimal taxValue = totalValue.multiply(vatRate, MathContext.DECIMAL32);
        BigDecimal withTaxValue = totalValue.add(taxValue);

        taxValue = InvoiceRoundingService.roundAmount(taxValue, invoiceInfo.invoiceRounding());
        withTaxValue = InvoiceRoundingService.roundAmount(withTaxValue, invoiceInfo.invoiceRounding());

        InvoiceSummarizedData result = new InvoiceSummarizedData();
        result.setInvoiceInfo(invoiceInfo);
        result.setServiceName(serviceName);
        result.setInvoiceNumber(invoiceNumber);
        result.setNetAmount(totalValue);
        result.setGrossAmount(withTaxValue);
        result.setTaxAmount(taxValue);
        result.setBusinessAccountId(businessAccountId);
        return result;
    }
}