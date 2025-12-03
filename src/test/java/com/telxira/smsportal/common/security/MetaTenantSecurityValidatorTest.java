package com.telxira.smsportal.common.security;

import com.telxira.smsportal.meta.authorization.core.domain.Role;
import com.telxira.smsportal.meta.core.model.MetaTenant;
import com.telxira.smsportal.meta.core.require.MetaTenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MetaTenantSecurityValidatorTest {

    @Mock
    private MetaTenantRepository metaTenantRepository;

    private SecurityValidator securityValidator;

    @BeforeEach
    void setUp() {
        securityValidator = new MetaTenantSecurityValidator(metaTenantRepository);
    }

    @Test
    void shouldReturnTrueWhenUserIsAuthorized() {
        UUID businessAccountId = UUID.randomUUID();
        AuthenticatedUserClaims userClaims =
                new AuthenticatedUserClaims(Role.ROLE_USER, "appId", businessAccountId.toString());

        MetaTenant tenant = new MetaTenant().setExternalId(businessAccountId);

        when(metaTenantRepository.findByExternalId(businessAccountId))
                .thenReturn(Optional.of(tenant));
        Mono<Boolean> result = securityValidator.isAuthorizedForBusinessAccountUser(userClaims, String.valueOf(businessAccountId));
        StepVerifier.create(result)
                .expectNext(true).verifyComplete();
    }

    @Test
    void shouldThrowAccessDeniedWhenUserIsNotAuthorized() {
        UUID businessAccountId = UUID.randomUUID();
        AuthenticatedUserClaims userClaims =
                new AuthenticatedUserClaims(Role.ROLE_USER, "appId", "b359c6b7-2df4-48b9-8f1c-906acbdec673");

        MetaTenant tenant = new MetaTenant().setExternalId(businessAccountId);

        when(metaTenantRepository.findByExternalId(businessAccountId))
                .thenReturn(Optional.of(tenant));
        Mono<Boolean> result = securityValidator.isAuthorizedForBusinessAccountUser(userClaims, String.valueOf(businessAccountId));
        StepVerifier.create(result)
                .expectError(AccessDeniedException.class)
                .verify();
    }

    @Test
    void shouldThrowAccessDeniedWhenBusinessAccountNotFound() {
        UUID businessAccountId = UUID.randomUUID();
        AuthenticatedUserClaims userClaims =
                new AuthenticatedUserClaims(Role.ROLE_USER, "appId", businessAccountId.toString());

        when(metaTenantRepository.findByExternalId(businessAccountId))
                .thenReturn(Optional.empty());
        Mono<Boolean> result = securityValidator.isAuthorizedForBusinessAccountUser(userClaims, String.valueOf(businessAccountId));
        StepVerifier.create(result)
                .expectError(AccessDeniedException.class)
                .verify();
    }

    @Test
    void shouldReturnTrueWhenUserIsAdmin() {
        String businessAccountId = "123";
        AuthenticatedUserClaims userClaims = new AuthenticatedUserClaims(Role.ROLE_ADMIN, "appId",
                UUID.randomUUID().toString());

        Mono<Boolean> result = securityValidator.isAdminOrAuthorizedForBusinessAccountUser(userClaims, businessAccountId);
        StepVerifier.create(result)
                .expectNext(true)
                .verifyComplete();
    }

}