package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.MetaPriceList;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface PriceListEntityRepository extends JpaRepository<MetaPriceList, Long> {

    List<MetaPriceList> findByTenantId(Long metaTenant);

}