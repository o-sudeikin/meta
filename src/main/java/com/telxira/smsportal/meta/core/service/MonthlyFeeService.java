package com.telxira.smsportal.meta.core.service;

import com.telxira.smsportal.meta.core.model.MetaTenant;
import com.telxira.smsportal.meta.core.model.WhatsappPriceListMonthlyFee;
import com.telxira.smsportal.meta.outbound.persistence.MetaTenantEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.WhatsappPriceListMonthlyFeeEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MonthlyFeeService {

    private final WhatsappPriceListMonthlyFeeEntityRepository whatsappPriceListMonthlyFeeEntityRepository;
    private final MetaTenantEntityRepository tenantRepository;

    public WhatsappPriceListMonthlyFee findByTenantId(long tenantId){
        return whatsappPriceListMonthlyFeeEntityRepository.findByTenantId(tenantId);
    }

    @Transactional
    public WhatsappPriceListMonthlyFee updateFee(UUID tenantExternalId, BigDecimal fee){
        MetaTenant tenant = tenantRepository.findByExternalId(tenantExternalId).orElseThrow(IllegalStateException::new);
        WhatsappPriceListMonthlyFee priceListMonthlyFee = whatsappPriceListMonthlyFeeEntityRepository.findByTenantId(tenant.getId());
        priceListMonthlyFee.setFee(fee);
        return whatsappPriceListMonthlyFeeEntityRepository.save(priceListMonthlyFee);
    }

}
