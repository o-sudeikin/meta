package com.telxira.smsportal.meta.outbound.grpc;

import com.telxira.smsportal.meta.core.require.ResellerRepository;
import com.telxira.smsportal.meta.core.vo.ResellerCustomerInfo;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.UUID;

@Component
@Profile("!local & !dev & !test & !uat & !gms-cloud")
public class NoOpResellerRepository implements ResellerRepository {
    @Override
    public ResellerCustomerInfo retrieveCustomerIdsForReseller(UUID resellerId) {
        return new ResellerCustomerInfo(false, Collections.emptyList());
    }
}
