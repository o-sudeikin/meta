package com.telxira.smsportal.meta.authorization.outbound;

import com.telxira.smsportal.meta.authorization.core.domain.Role;
import com.telxira.smsportal.meta.authorization.core.domain.User;
import com.telxira.smsportal.meta.expose.Encodable;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

@Slf4j
public class AuthUserSupplier implements Supplier<Mono<User>> {
  @Override
  public Mono<User> get() {
    return ReactiveSecurityContextHolder.getContext()
        .map(SecurityContext::getAuthentication)
        .map(
            authentication -> {
              List<Role> roles = authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority)
                  .map(s -> Encodable.Decoder.decodeOrNull(Role.class, s))
                  .filter(Objects::nonNull)
                  .toList();
              return new User(
                  authentication.getName(),
                  null,
                  true,
                  roles
              );
            }
        );
  }
}
