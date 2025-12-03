package com.telxira.smsportal.meta.core.service;

import com.telxira.smsportal.meta.core.model.MetaPriceList;
import com.telxira.smsportal.meta.core.model.request.PriceListRequestData;
import com.telxira.smsportal.meta.core.model.request.PriceListUpdateRequestData;
import com.telxira.smsportal.meta.core.usecase.TenantExistsUseCase;
import com.telxira.smsportal.meta.outbound.persistence.PriceListEntityRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class PriceListService {

    private final TenantService tenantService;
    private final TenantExistsUseCase tenantExistsUseCase;
    private final PriceListEntityRepository priceListEntityRepository;

    public MetaPriceList save(String tenantExternalId, PriceListRequestData requestData){
        var tenant = tenantService.getByExternalId(UUID.fromString(tenantExternalId));
        MetaPriceList metaPriceList = new MetaPriceList();
        metaPriceList.setCountryCode(requestData.getCountryCode());
        metaPriceList.setAuthenticationPrice(requestData.getAuthenticationPrice());
        metaPriceList.setUtilityPrice(requestData.getUtilityPrice());
        metaPriceList.setServicePrice(requestData.getServicePrice());
        metaPriceList.setMarketingPrice(requestData.getMarketingPrice());
        metaPriceList.setTenant(tenant);
        return priceListEntityRepository.save(metaPriceList);
    }

    @Transactional
    public MetaPriceList update(UUID tenantExternalId, PriceListUpdateRequestData requestData){
        tenantExistsUseCase.checkTenantCanBeProceed(tenantExternalId);
        MetaPriceList byId = priceListEntityRepository.findById(requestData.getId())
                .orElseThrow(IllegalStateException::new);
        byId.setServicePrice(requestData.getServicePrice());
        byId.setMarketingPrice(requestData.getMarketingPrice());
        byId.setUtilityPrice(requestData.getUtilityPrice());
        byId.setAuthenticationPrice(requestData.getAuthenticationPrice());
        return priceListEntityRepository.save(byId);
    }

    @Transactional
    public void delete(UUID tenantExternalId, Long id){
        tenantExistsUseCase.checkTenantCanBeProceed(tenantExternalId);
        priceListEntityRepository.deleteById(id);
    }
}
