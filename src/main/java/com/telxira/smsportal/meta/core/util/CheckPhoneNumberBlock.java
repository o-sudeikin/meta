package com.telxira.smsportal.meta.core.util;

import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;
import lombok.experimental.UtilityClass;

@UtilityClass
public class CheckPhoneNumberBlock {

    private final PhoneNumberUtil phoneUtil = PhoneNumberUtil.getInstance();

    public static boolean isNumberBlocked(String phoneNumber) {
        if (phoneNumber.startsWith("+1")) {
            try {
                Phonenumber.PhoneNumber number = phoneUtil.parse(phoneNumber, "US");
                String region = phoneUtil.getRegionCodeForNumber(number);
                return !("CA".equals(region) || "US".equals(region));
            } catch (Exception e) {
                throw new NumberFormatException("Number format not available " + phoneNumber);
            }
        } else {
            return false;
        }
    }

}
