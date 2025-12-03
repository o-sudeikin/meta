package com.telxira.smsportal.pricing;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class PhoneNumbersPricing {

    @NotEmpty
    private List<String> phoneNumbers;
}
