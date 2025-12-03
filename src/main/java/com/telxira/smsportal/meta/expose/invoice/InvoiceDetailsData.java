package com.telxira.smsportal.meta.expose.invoice;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Builder
@Data
public class InvoiceDetailsData {

    private String msgType;
    private String destination;
    private BigDecimal rate;
    private Integer msgCount;
    private BigDecimal income;
}