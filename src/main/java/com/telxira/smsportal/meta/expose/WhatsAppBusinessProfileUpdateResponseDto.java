package com.telxira.smsportal.meta.expose;

import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppBusinessProfileUpdateResponse;

public record WhatsAppBusinessProfileUpdateResponseDto(
        Boolean success
) {
    public static WhatsAppBusinessProfileUpdateResponseDto from(WhatsAppBusinessProfileUpdateResponse response) {
        return new WhatsAppBusinessProfileUpdateResponseDto(response.success());
    }
}
