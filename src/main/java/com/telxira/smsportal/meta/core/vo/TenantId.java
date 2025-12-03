package com.telxira.smsportal.meta.core.vo;

import java.util.UUID;

public class TenantId {
    private final UUID tenantId;

    private TenantId(UUID tenantId) {
        this.tenantId = tenantId;
    }

    public static TenantId of(UUID tenantId) {
        return new TenantId(tenantId);
    }

    public UUID value() {
        return this.tenantId;
    }
}
