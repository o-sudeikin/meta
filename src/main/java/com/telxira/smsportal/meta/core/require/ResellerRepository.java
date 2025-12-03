package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.core.vo.ResellerCustomerInfo;

import java.util.UUID;

public interface ResellerRepository {
    ResellerCustomerInfo retrieveCustomerIdsForReseller(UUID resellerId);

}
