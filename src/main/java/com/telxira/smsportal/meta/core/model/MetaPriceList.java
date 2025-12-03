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
public class MetaPriceList {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne
    private MetaTenant tenant;

    @NotNull
    private Integer countryCode;

    @NotNull
    private BigDecimal marketingPrice;

    @NotNull
    private BigDecimal utilityPrice;

    @NotNull
    private BigDecimal authenticationPrice;

    @NotNull
    private BigDecimal servicePrice;

}
