package com.telxira.smsportal.meta.expose;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.Instant;

@Data
public class CdrFilter {

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private Instant creationDateAfter;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private Instant creationDateBefore;

    private String sender;
    private String receiver;
    private String destination;
    private Long account;
    private BigDecimal rate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private Instant lastStatusTimeAfter;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private Instant lastStatusTimeBefore;

    private String lastStatus;
    private String statusDetails;
}
