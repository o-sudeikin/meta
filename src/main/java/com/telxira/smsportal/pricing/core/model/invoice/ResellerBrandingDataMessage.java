package com.telxira.smsportal.pricing.core.model.invoice;

public record ResellerBrandingDataMessage(
        Boolean logoOnRight,
        Double invoiceLogoScale,
        String invoiceNumberPrefix,
        String invoiceFontMainColor,
        String invoiceFontSecondaryColor,
        String invoiceBackgroundColor,
        String invoiceThankYouColor,
        String invoiceItemsHashColor,
        String invoiceExcelBorderColor,
        String invoiceExcelBackgroundLightColor,
        String invoiceExcelBackgroundColor,
        byte[] logo
) {}
