package com.telxira.smsportal.pricing.adapter.inbound.invoicing;

import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.pricing.core.model.invoice.*;
import com.telxira.smsportal.pricing.core.port.outbound.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.nio.ByteBuffer;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.telxira.smsportal.pricing.adapter.inbound.invoicing.InvoiceConstants.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class InvoiceService {

    private final S3Service s3Service;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceDynamicQueryBuilder invoiceDynamicQueryBuilder;
    private final ApplicationEventPublisher eventPublisher;

    public Page<Invoice> getListInvoices(Map<String, String> params, Pageable pageable, String businessAccountId) {
        return invoiceDynamicQueryBuilder.findAllWithFilter(params, pageable, businessAccountId);
    }

    public Mono<String> resendInvoice(String id) {
        invoiceRepository.findById(id).ifPresent(invoice -> {
            eventPublisher.publishEvent(new InvoiceResendEvent(invoice));
        });
        return Mono.empty();
    }

    public void editInvoice(String id, InvoiceStatus status) {
        Optional<Invoice> byId = invoiceRepository.findById(id);
        if (byId.isPresent()) {
            Invoice invoice = byId.get();
            invoice.setStatus(status);
            invoiceRepository.save(invoice);
        }
    }

    public Map<InvoiceDataType, String> uploadFile(Invoice invoice,
                                                   Flux<ByteBuffer> pdfContent,
                                                   Flux<ByteBuffer> excelContent) {
        String pdfKey = s3Service.generateKey(invoice.getBusinessAccountId(), PDF_SUFFIX);
        String excelKey = s3Service.generateKey(invoice.getBusinessAccountId(), EXCEL_SUFFIX);
        s3Service.uploadInvoicesPairFiles(invoice.getInvoiceNumber(), pdfKey, excelKey, pdfContent, excelContent)
                .subscribe();
        return Map.of(InvoiceDataType.SUMMARIZED, pdfKey, InvoiceDataType.DETAILED, excelKey);
    }

    public Mono<ResponseEntity<Flux<ByteBuffer>>> downloadFile(String fileExtension, String invoiceId) {
        Optional<Invoice> invoiceOptional = invoiceRepository.findById(invoiceId);
        if (invoiceOptional.isPresent()) {
            Invoice invoice = invoiceOptional.get();
            String url = fileExtension.equals(PDF_SUFFIX) ? invoice.getPdfUrl() : invoice.getExcelUrl();
            return s3Service.downloadInvoice(url);
        }
        return Mono.error(new Exception("Invoice not found"));
    }

    public void createInvoice(InvoiceDataMessage invoiceDataMessage,
                              MetaAccount metaAccount, List<InvoiceData> invoiceData, String invoiceNumber,
                              Map<InvoiceDataType, Flux<ByteBuffer>> invoiceFiles) {
        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(invoiceNumber);
        invoice.setBusinessAccountId(metaAccount.businessAccountId());
        invoice.setStatus(InvoiceStatus.IN_PROGRESS);

        InvoiceSummarizedData summarizedData = (InvoiceSummarizedData) invoiceData.stream()
                .filter(id -> InvoiceDataType.SUMMARIZED.equals(id.getType()))
                .findFirst().orElseThrow(() -> new InvoiceGenerationException("Missing SUMMARIZED invoice data element"));

        invoice.setAmount(summarizedData.getGrossAmount());

        InvoiceDataMessage invoiceInfo = summarizedData.getInvoiceInfo();
        invoice.setCurrency(invoiceInfo.customerCurrency());
        invoice.setCustomerId(invoiceDataMessage.customerId());
        invoice.setCustomerName(invoiceInfo.customerName());
        invoice.setIssueDate(LocalDate.now());
        invoice.setSaleDate(invoiceInfo.to());
        invoice.setDueDate(calculateDueDate(invoiceInfo.to(), invoiceInfo.customerPaymentTerms()));
        invoice.setPeriodFrom(invoiceInfo.from());
        invoice.setPeriodTo(invoiceInfo.to());
        Invoice invoiceInProgress = invoiceRepository.save(invoice);

        try {
            Map<InvoiceDataType, String> invoiceUrlMap = uploadFile(invoiceInProgress, invoiceFiles.get(InvoiceDataType.SUMMARIZED), invoiceFiles.get(InvoiceDataType.DETAILED));
            invoiceInProgress.setPdfUrl(invoiceUrlMap.get(InvoiceDataType.SUMMARIZED));
            invoiceInProgress.setExcelUrl(invoiceUrlMap.get(InvoiceDataType.DETAILED));
            invoiceInProgress.setStatus(invoiceInfo.autoAcceptInvoice() ? InvoiceStatus.OPEN : InvoiceStatus.DRAFT);
            invoiceRepository.save(invoiceInProgress);
        } catch (Exception e) {
            invoiceInProgress.setStatus(InvoiceStatus.ERROR);
            invoiceInProgress.setErrors(e.getMessage());
            invoiceRepository.save(invoiceInProgress);
        }
    }

    private LocalDate calculateDueDate(LocalDate saleDate, Integer paymentTermsDays) {
        return saleDate.plusDays(paymentTermsDays);
    }
}
