package com.telxira.smsportal.meta.outbound.persistence;


import com.telxira.smsportal.meta.core.model.WhatsappPriceListMonthlyFee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;


public interface WhatsappPriceListMonthlyFeeEntityRepository extends JpaRepository<WhatsappPriceListMonthlyFee, Long> {

    WhatsappPriceListMonthlyFee findByTenantId(long tenant);

}