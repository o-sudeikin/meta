package com.telxira.smsportal.meta.core.model.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Getter
@Setter
@Accessors(chain = true)
public class PriceListRequestData {

    @NotNull
    Integer countryCode;

    @NotNull
    @PositiveOrZero
    BigDecimal marketingPrice;

    @NotNull
    @PositiveOrZero
    BigDecimal utilityPrice;

    @NotNull
    @PositiveOrZero
    BigDecimal servicePrice;

    @NotNull
    @PositiveOrZero
    BigDecimal authenticationPrice;

}
