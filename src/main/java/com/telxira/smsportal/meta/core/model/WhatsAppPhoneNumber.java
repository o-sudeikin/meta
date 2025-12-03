package com.telxira.smsportal.meta.core.model;

public record WhatsAppPhoneNumber(
        String verifiedName,
        String displayPhoneNumber,
        String numberId,
        String qualityRating,
        PhoneNumberStatus status
) {}