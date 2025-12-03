package com.telxira.smsportal.meta.core.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class WhatsappPriceListMonthlyFee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @OneToOne
    private MetaTenant tenant;

    @NotNull
    private BigDecimal fee;

    @NotNull
    private BigDecimal defaultMarketingPrice;

    @NotNull
    private BigDecimal defaultUtilityPrice;

    @NotNull
    private BigDecimal defaultAuthenticationPrice;

    @NotNull
    private BigDecimal defaultServicePrice;

}
