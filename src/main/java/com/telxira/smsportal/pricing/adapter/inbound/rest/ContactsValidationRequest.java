package com.telxira.smsportal.pricing.adapter.inbound.rest;

import java.util.List;

public record ContactsValidationRequest(List<ContactDto> contacts) {

    public record ContactDto(
            String id,
            String firstName,
            String lastName,
            String mobilePhone
    ) {
    }
}