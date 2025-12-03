package com.telxira.smsportal.pricing.adapter.inbound.rest.expose;

import com.telxira.smsportal.meta.core.model.DictionaryDialCode;
import lombok.Builder;

@Builder
public record DialCodeDto (
        String dialCode,
        String countryName,
        String countryCode
){
    public static DialCodeDto from(DictionaryDialCode entity) {
        return DialCodeDto.builder()
                .countryCode(entity.getCode())
                .countryName(entity.getName())
                .dialCode(entity.getDialCode())
                .build();
    }
}
