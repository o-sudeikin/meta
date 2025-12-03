package com.telxira.smsportal.meta.core.model.balance;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class CategoryData {
    private long amount;
    private BigDecimal unitCost;

    public BigDecimal getTotalCost(){
        return BigDecimal.valueOf(this.amount).multiply(this.unitCost);
    }
}
