package com.telxira.smsportal.pricing.core.model.invoice;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.telxira.smsportal.meta.expose.typed.template.parameter.ISOCurrencyCodes;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Data
@Table(name = "invoices")
public class Invoice {

    @Id
    @Column(name = "invoice_number", nullable = false)
    private String invoiceNumber;

    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ISOCurrencyCodes currency;

    @Enumerated(EnumType.STRING)
    private InvoiceStatus status;

    @Column(name = "customer_id", nullable = false)
    private Integer customerId;

    @Column(name = "customer_name", nullable = false)
    private String customerName;

    @Column(name = "business_account_id", nullable = false)
    private String businessAccountId;

    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;

    @Column(name = "sale_date", nullable = false)
    private LocalDate saleDate;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "period_from", nullable = false)
    private LocalDate periodFrom;

    @Column(name = "period_to", nullable = false)
    private LocalDate periodTo;

    @Column(columnDefinition = "BIT(1) default false")
    private boolean deleted;

    private String errors;
    @Column(name = "pdf_url")
    private String pdfUrl;
    @Column(name = "xls_url")
    private String excelUrl;

}
