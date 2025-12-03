package com.telxira.smsportal.common.security;

import com.telxira.smsportal.meta.authorization.core.domain.Role;
import io.jsonwebtoken.Claims;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class JwtClaimsExtractor {

    public Mono<AuthenticatedUserClaims> extractClaims() {
        return ReactiveSecurityContextHolder.getContext()
                .switchIfEmpty(Mono.error(new IllegalStateException("Security context is empty")))
                .map(SecurityContext::getAuthentication)
                .flatMap(authentication -> {
                    if (authentication.getDetails() instanceof Claims claims) {
                        return Mono.just(from(claims));
                    }
                    return Mono.error(new IllegalStateException("Invalid authentication details"));
                });
    }

    private AuthenticatedUserClaims from(Claims claims) {
        return AuthenticatedUserClaims.builder()
                .role(getRole(claims))
                .appId((String) claims.get(JwtClaims.APP_ID.getValue()))
                .customerUUID((String) claims.get(JwtClaims.CUSTOMER_UUID.getValue()))
                .build();
    }

    private static Role getRole(Claims claims) {
        Object role = claims.get(JwtClaims.ROLE.getValue());
        if (role instanceof List<?> roleList && !roleList.isEmpty()) {
            return Role.valueOf(roleList.get(0).toString());
        }
        throw new IllegalStateException("Role claim is missing or has an invalid format");
    }

    private enum JwtClaims {
        APP_ID("appId"),
        ROLE("role"),
        CUSTOMER_UUID("customerUUID");

        private final String value;

        JwtClaims(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }
}
