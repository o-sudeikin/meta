package com.telxira.smsportal.meta.core.vo;

import java.util.List;
import java.util.UUID;

public record ResellerCustomerInfo(
        boolean isReseller,
        List<UUID> customerIds
) {
}
