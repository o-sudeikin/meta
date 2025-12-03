package com.telxira.smsportal.pricing.core.model.invoice;

import com.telxira.smsportal.meta.expose.typed.template.parameter.ISOCurrencyCodes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record InvoiceDataMessage(
        String companyName,
        String companyVatNumber,
        List<String> companyAddressLines,
        String companyCityCodeCountyLine,
        Boolean invoiceRounding,

        UUID customerUuid,
        Integer customerId,
        String customerName,
        String customerVatNumber,
        String customerInfo,
        Integer customerBillingInterval,
        LocalDate customerStartDate,
        BigDecimal customerVatRate,
        String customerLanguage,
        String address,
        String postalCode,
        String city,
        String region,
        String country,
        String addressDelivery,
        String postalCodeDelivery,
        String cityDelivery,
        String regionDelivery,
        String countryDelivery,
        Boolean autoAcceptInvoice,
        ISOCurrencyCodes customerCurrency,
        LocalDate from,
        LocalDate to,
        Integer customerPaymentTerms,

        InvoiceDataMessageFooterData footerData,
        ResellerBrandingDataMessage resellerBrandingData
) {
}
