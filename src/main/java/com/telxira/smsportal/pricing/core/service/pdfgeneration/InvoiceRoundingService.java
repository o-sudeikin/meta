package com.telxira.smsportal.pricing.core.service.pdfgeneration;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class InvoiceRoundingService {
    public static BigDecimal roundAmount(BigDecimal number, boolean isRounded) {
        if (!isRounded) {
            return number.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal multiplied = number.multiply(BigDecimal.valueOf(100));
        BigDecimal remainder = multiplied.remainder(BigDecimal.valueOf(5));

        if (remainder.compareTo(BigDecimal.ZERO) < 0) {
            remainder = remainder.add(BigDecimal.valueOf(5));
        }

        if (remainder.compareTo(BigDecimal.valueOf(2.5)) >= 0) {
            multiplied = multiplied.add(BigDecimal.valueOf(5).subtract(remainder));
        } else {
            multiplied = multiplied.subtract(remainder);
        }

        return multiplied.divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

}
