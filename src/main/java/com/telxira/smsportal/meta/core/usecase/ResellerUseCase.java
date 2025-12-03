package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.require.ResellerRepository;
import com.telxira.smsportal.meta.core.vo.ResellerCustomerInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ResellerUseCase {
    private final ResellerRepository resellerRepository;

    public ResellerCustomerInfo getResellerInfo(UUID resellerId) {
        return resellerRepository.retrieveCustomerIdsForReseller(resellerId);
    }
}
