package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record WhatsAppNumberStatusResponse(@JsonProperty(value = "display_phone_number") String displayPhoneNumber,
                                           String status) {
}
