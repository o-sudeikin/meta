package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.core.vo.TenantId;
import com.telxira.smsportal.meta.expose.CdrDTO;
import com.telxira.smsportal.meta.expose.CdrFilter;
import com.telxira.smsportal.meta.expose.CdrFilterV2;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

public interface CdrReadRepository {
    Slice<CdrDTO> findCdrs(TenantId tenantId, CdrFilter cdrFilter, Pageable pageable);

    Slice<CdrDTO> findCdrsV2(TenantId tenantId, CdrFilterV2 cdrFilter, Pageable pageable);
}
