package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.require.CdrReadRepository;
import com.telxira.smsportal.meta.core.vo.TenantId;
import com.telxira.smsportal.meta.expose.CdrDTO;
import com.telxira.smsportal.meta.expose.CdrFilter;
import com.telxira.smsportal.meta.expose.CdrFilterV2;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
@Component
public class GetCdrsUseCase {

    private final CdrReadRepository cdrReadRepository;

    public Mono<Slice<CdrDTO>> getCdrs(TenantId tenantId, CdrFilter cdrFilter, Pageable pageable) {
        return Mono.just(cdrReadRepository.findCdrs(tenantId, cdrFilter, pageable));
    }

    public Mono<Slice<CdrDTO>> getCdrsV2(TenantId tenantId, CdrFilterV2 cdrFilter, Pageable pageable) {
        return Mono.just(cdrReadRepository.findCdrsV2(tenantId, cdrFilter, pageable));
    }
}
