package com.telxira.smsportal.meta.core.require;


import com.telxira.smsportal.meta.core.model.MetaPriceList;

import java.util.List;

public interface WhatsappPriceListRepository {
    List<MetaPriceList> findByTenantId(Long metaTenant);

}
