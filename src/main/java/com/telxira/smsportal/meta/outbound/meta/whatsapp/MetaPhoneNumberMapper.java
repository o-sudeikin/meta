package com.telxira.smsportal.meta.outbound.meta.whatsapp;

import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.PhoneNumberStatus;
import com.telxira.smsportal.meta.expose.tenancy.MetaPhoneNumberDto;
import org.springframework.stereotype.Component;

@Component
public class MetaPhoneNumberMapper {

    public MetaPhoneNumberDto mapToDto(MetaPhoneNumber metaPhoneNumber, PhoneNumberStatus status) {
        MetaAccount account = metaPhoneNumber.account();
        return MetaPhoneNumberDto.builder()
                .businessAccountId(account.businessAccountId())
                .phoneNumberId(metaPhoneNumber.source())
                .externalId(metaPhoneNumber.externalId())
                .phoneNumber(metaPhoneNumber.phoneNumber())
                .name(metaPhoneNumber.name())
                .status(status != null ? status : metaPhoneNumber.status())
                .isActive(metaPhoneNumber.isActive())
                .build();
    }

    public MetaPhoneNumberDto mapToDto(MetaPhoneNumber metaPhoneNumber) {
        MetaAccount account = metaPhoneNumber.account();
        return MetaPhoneNumberDto.builder()
                .businessAccountId(account.businessAccountId())
                .phoneNumberId(metaPhoneNumber.source())
                .externalId(metaPhoneNumber.externalId())
                .phoneNumber(metaPhoneNumber.phoneNumber())
                .name(metaPhoneNumber.name())
                .status(metaPhoneNumber.status())
                .isActive(metaPhoneNumber.isActive())
                .build();
    }
}