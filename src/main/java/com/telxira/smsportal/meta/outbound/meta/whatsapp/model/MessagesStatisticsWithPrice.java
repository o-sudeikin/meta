package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class MessagesStatisticsWithPrice {
    private LocalDate date;
    private String category;
    private String country;
    private Integer count;
    private BigDecimal price;
    private boolean isPaid;
}