package com.telxira.smsportal.common.security.annotations;

import com.telxira.smsportal.common.security.JwtClaimsExtractor;
import com.telxira.smsportal.common.security.SecurityValidator;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Map;

@Aspect
@Component
@RequiredArgsConstructor
public class AccountAccessAspect {

    private final JwtClaimsExtractor jwtClaimsExtractor;
    private final Map<String, SecurityValidator> securityValidators;

    @Around("@annotation(CheckAccountAccess)")
    public Object checkAccess(ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        CheckAccountAccess annotation = method.getAnnotation(CheckAccountAccess.class);
        Class<? extends SecurityValidator> validatorClass = annotation.validator();
        String beanName = Character.toLowerCase(validatorClass.getSimpleName().charAt(0))
                + validatorClass.getSimpleName().substring(1);
        SecurityValidator securityValidator = securityValidators.get(beanName);

        String account = extractMethodParams(joinPoint);
        if (account == null) {
            throw new IllegalArgumentException("Method does not contain a businessAccountId parameter.");
        }

        Mono<Void> access = createAccessCheck(securityValidator, account);

        return switch (signature.getReturnType().getSimpleName()) {
            case "Mono" -> handleMono(joinPoint, access);
            case "Flux" -> handleFlux(joinPoint, access);
            default -> handleSync(joinPoint, access);
        };
    }

    private Mono<Void> createAccessCheck(SecurityValidator validator, String account) {
        return jwtClaimsExtractor.extractClaims()
                .flatMap(claims -> validator.isAdminOrAuthorizedForBusinessAccountUser(claims, account))
                .filter(Boolean::booleanValue)
                .switchIfEmpty(Mono.error(() -> new AccessDeniedException("Access denied")))
                .then();
    }

    private Mono<?> handleMono(ProceedingJoinPoint joinPoint, Mono<Void> access) {
        return access.then(Mono.defer(() -> {
            try {
                Object result = joinPoint.proceed();
                if (result instanceof Mono<?> mono) {
                    return mono;
                }
                return Mono.justOrEmpty(result);
            } catch (Throwable e) {
                return Mono.error(e);
            }
        }));
    }

    private Flux<?> handleFlux(ProceedingJoinPoint joinPoint, Mono<Void> access) {
        return access.thenMany(Flux.defer(() -> {
            try {
                Object result = joinPoint.proceed();
                if (result instanceof Flux<?> flux) {
                    return flux;
                }
                throw new IllegalStateException("Expected Flux return type but got: " + result.getClass().getSimpleName());
            } catch (Throwable e) {
                return Flux.error(new IllegalStateException("Unsupported return type"));
            }
        }));
    }

    private Mono<?> handleSync(ProceedingJoinPoint joinPoint, Mono<Void> access) {
        return access.then(Mono.fromCallable(() -> {
            try {
                return joinPoint.proceed();
            } catch (Throwable e) {
                throw new RuntimeException(e);
            }
        }));
    }

    private String extractMethodParams(ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Parameter[] parameters = method.getParameters();
        Object[] args = joinPoint.getArgs();

        for (int i = 0; i < parameters.length; i++) {
            if (parameters[i].isAnnotationPresent(PathVariable.class)
                    || parameters[i].isAnnotationPresent(RequestParam.class)) {
                return args[i] != null ? args[i].toString() : null;
            }
        }
        throw new IllegalArgumentException("Method does not contain a @PathVariable or @RequestParam.");
    }

}
