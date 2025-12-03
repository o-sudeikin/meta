package com.telxira.smsportal.meta.outbound.meta.whatsapp;

import com.telxira.smsportal.meta.core.model.PhoneNumberStatus;
import com.telxira.smsportal.meta.core.model.WhatsAppPhoneNumber;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppPhoneNumberResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PhoneNumberMapper {

    public List<WhatsAppPhoneNumber> map(WhatsAppPhoneNumberResponse response) {
        if (response == null || response.getPhoneNumberDataList() == null) {
            return List.of();
        }

        return response.getPhoneNumberDataList().stream()
                .map(data -> new WhatsAppPhoneNumber(
                        data.getVerifiedName(),
                        data.getDisplayPhoneNumber(),
                        data.getId(),
                        data.getQualityRating(),
                        mapStatus(data.getStatus())
                ))
                .toList();
    }

    private static PhoneNumberStatus mapStatus(String status) {
        try {
            return PhoneNumberStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            return PhoneNumberStatus.UNKNOWN;
        }
    }
}
