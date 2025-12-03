package com.telxira.smsportal.common.security;

import com.telxira.smsportal.meta.authorization.core.domain.Role;
import lombok.Builder;

@Builder
public record AuthenticatedUserClaims(Role role, String appId, String customerUUID) {

    public boolean isAdmin() {
        return Role.ROLE_ADMIN.equals(this.role());
    }

}
