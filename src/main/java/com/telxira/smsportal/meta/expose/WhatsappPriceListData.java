package com.telxira.smsportal.meta.expose;

import com.telxira.smsportal.meta.core.model.MetaPriceList;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Builder
@Getter
@Setter
public class WhatsappPriceListData{
    private Long id;
    private String countryName;
    private String breakout;
    private BigDecimal marketing;
    private BigDecimal utility;
    private BigDecimal authentication;
    private BigDecimal service;

    public static WhatsappPriceListData from(MetaPriceList entity) {
        return WhatsappPriceListData.builder()
                .id(entity.getId())
                .countryName("UNKNOWN")
                .breakout(entity.getCountryCode().toString())
                .marketing(entity.getMarketingPrice())
                .utility(entity.getUtilityPrice())
                .authentication(entity.getAuthenticationPrice())
                .service(entity.getServicePrice())
                .build();
    }
}
