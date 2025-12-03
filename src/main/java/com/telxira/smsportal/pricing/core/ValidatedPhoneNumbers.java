package com.telxira.smsportal.pricing.core;

import java.util.List;

public record ValidatedPhoneNumbers(int phoneNumbers, List<String> countries) {
}
