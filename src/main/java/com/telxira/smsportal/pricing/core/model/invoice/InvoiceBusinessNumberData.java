package com.telxira.smsportal.pricing.core.model.invoice;

import java.util.Map;

public record InvoiceBusinessNumberData(Map<String, InvoiceCountryData> countries)  {
}
