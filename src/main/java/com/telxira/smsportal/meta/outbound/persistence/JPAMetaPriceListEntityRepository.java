package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.MetaPriceList;
import com.telxira.smsportal.meta.core.require.WhatsappPriceListRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@RequiredArgsConstructor
@Component
public class JPAMetaPriceListEntityRepository implements WhatsappPriceListRepository {

    private final PriceListEntityRepository repository;

    @Override
    public List<MetaPriceList> findByTenantId(Long metaTenant){
        return repository.findByTenantId(metaTenant);
    }
}
