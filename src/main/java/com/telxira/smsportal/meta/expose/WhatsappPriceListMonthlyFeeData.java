package com.telxira.smsportal.meta.expose;

import com.telxira.smsportal.meta.core.model.WhatsappPriceListMonthlyFee;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Getter
@Setter
@Accessors(chain = true)
public class WhatsappPriceListMonthlyFeeData {

    private BigDecimal fee;

    public static WhatsappPriceListMonthlyFeeData from(WhatsappPriceListMonthlyFee entity) {
        if (entity == null) {
            return new WhatsappPriceListMonthlyFeeData().setFee(BigDecimal.ZERO);
        }
        return new WhatsappPriceListMonthlyFeeData().setFee(entity.getFee());
    }
}
