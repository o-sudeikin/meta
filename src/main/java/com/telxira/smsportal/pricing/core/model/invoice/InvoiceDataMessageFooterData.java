package com.telxira.smsportal.pricing.core.model.invoice;

public record InvoiceDataMessageFooterData(
        String beneficiary,
        String bankName,
        String bankAccountAddress,
        String iban,
        String swift
) {}

