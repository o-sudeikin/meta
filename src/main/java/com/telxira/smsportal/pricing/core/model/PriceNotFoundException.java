package com.telxira.smsportal.pricing.core.model;

import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.DialCodeDto;

import java.time.LocalDate;

public class PriceNotFoundException extends RuntimeException {

    public PriceNotFoundException(LocalDate date, DialCodeDto dialCodeDto) {
        super("Could not find pricing at [%s] for [%s]".formatted(date, dialCodeDto));
    }
}
