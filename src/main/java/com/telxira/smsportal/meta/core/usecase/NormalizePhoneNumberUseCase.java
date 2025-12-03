package com.telxira.smsportal.meta.core.usecase;

import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.PhoneNumberUtil.PhoneNumberFormat;
import com.google.i18n.phonenumbers.Phonenumber.PhoneNumber;
import com.telxira.smsportal.meta.core.model.MetaDestination;
import lombok.SneakyThrows;

public class NormalizePhoneNumberUseCase {

    private final PhoneNumberUtil phoneNumberUtil;

    public NormalizePhoneNumberUseCase() {
        this.phoneNumberUtil = PhoneNumberUtil.getInstance();
    }

    @SneakyThrows
    public MetaDestination normalizePhoneNumber(String phoneNumberStr) {
        if (phoneNumberStr == null) {
            return null;
        }
        String numberToParse = addMissingPlus(phoneNumberStr);
        PhoneNumber phoneNumber = phoneNumberUtil.parse(numberToParse, null);
        return new MetaDestination()
                .destination(phoneNumberUtil.format(phoneNumber, PhoneNumberFormat.E164))
                .countryCode(phoneNumber.getCountryCode());
    }

    private static String addMissingPlus(String phoneNumber) {
        return phoneNumber.startsWith("+") ? phoneNumber : "+" + phoneNumber;
    }
}
