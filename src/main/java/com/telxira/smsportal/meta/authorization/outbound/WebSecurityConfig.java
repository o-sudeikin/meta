package com.telxira.smsportal.meta.authorization.outbound;

import com.telxira.smsportal.meta.authorization.core.domain.User;
import com.telxira.smsportal.meta.authorization.core.require.JWTTokenUtil;
import com.telxira.smsportal.meta.authorization.expose.TokensConfig;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Mono;

import java.util.function.Supplier;

@Configuration
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
@EnableConfigurationProperties(TokensConfig.class)
public class WebSecurityConfig {

    public WebSecurityConfig(TokensConfig tokensConfig) {
        this.tokensConfig = tokensConfig;
    }

    private final TokensConfig tokensConfig;

    @Bean
    public JWTTokenUtil internalAPIJWTTokenUtil() {
        return new JWTTokenUtilImpl(tokensConfig.getSecret());
    }

    @Bean
    public AuthenticationManager authenticationManager(JWTTokenUtil aggregatedJWTTokenUtil) {
        return new AuthenticationManager(aggregatedJWTTokenUtil);
    }

    @Bean
    public SecurityContextRepository securityContextRepository(AuthenticationManager authenticationManager) {
        return new SecurityContextRepository(authenticationManager);
    }

    @Bean
    public Supplier<Mono<User>> authenticatedUserProvider() {
        return new AuthUserSupplier();
    }

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http,
                                                         AuthenticationManager authenticationManager,
                                                         SecurityContextRepository securityContextRepository) {
        return http
                .exceptionHandling(exceptionHandling ->
                        exceptionHandling
                                .authenticationEntryPoint((serverWebExchange, e) ->
                                        Mono.fromRunnable(() -> serverWebExchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED)))
                                .accessDeniedHandler((serverWebExchange, e) ->
                                        Mono.fromRunnable(() -> serverWebExchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN)))
                )
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .authenticationManager(authenticationManager)
                .securityContextRepository(securityContextRepository)
                .authorizeExchange(authorizeExchangeSpec -> {
                    authorizeExchangeSpec
                            .pathMatchers(HttpMethod.OPTIONS).permitAll()
                            .pathMatchers(PUBLIC_ACCESS_ANT_PATTERNS).permitAll()
                            .anyExchange().authenticated();
                }).build();
    }

    public static final String[] PUBLIC_ACCESS_ANT_PATTERNS = new String[]{
            "/api/whatsapp/webhooks/*",
            "/api/messenger/webhooks/*",
            "/api/instagram/webhooks/*",
            "/api/whatsapp/webhooks",
            "/api/messenger/webhooks",
            "/api/instagram/webhooks",
            "/api/media/**",
            "/favicon.ico",
            "/v3/api-docs",
            "/swagger-ui.html",
            "/webjars/swagger-ui/*",
            "/v3/api-docs/swagger-config"};
}
