package com.telxira.smsportal.meta.outbound.exception;

import com.telxira.smsportal.meta.core.model.MetaAnalyticsException;
import com.telxira.smsportal.pricing.core.model.*;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import reactor.core.publisher.Mono;

import static java.util.stream.Collectors.joining;

@Slf4j
@RestControllerAdvice
public class MetaControllerAdvice {

    @ExceptionHandler(MetaGeneralException.class)
    public Mono<ResponseEntity<String>> handleWhatsAppException(MetaGeneralException ex) {
        log.error("{} -> uuid: {}", ex.getClassName(), ex.getUuid(), ex);
        return Mono.just(new ResponseEntity<>(ex.getBody(), ex.getHttpStatus()));
    }

    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<ErrorResponseData>> handleException(Exception ex) {
        log.error("{} -> message: {}", ex.getClass(), ex.getMessage(), ex);
        if (ex instanceof AccessDeniedException) {
            ErrorResponseData errorResponse = new ErrorResponseData("Access Denied.", HttpStatus.FORBIDDEN);
            return Mono.just(new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN));
        }
        ErrorResponseData errorResponse = new ErrorResponseData("An error occurred. Please contact support.", HttpStatus.INTERNAL_SERVER_ERROR);
        return Mono.just(new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR));
    }

    @ExceptionHandler(GrpcResponseException.class)
    public Mono<ResponseEntity<ErrorResponseData>> handleGrpcException(Exception ex) {
        log.error("{} -> message: {}", ex.getClass(), ex.getMessage(), ex);
        if (ex instanceof GrpcResponseException) {
            ErrorResponseData errorResponse = new ErrorResponseData(ex.getMessage(), ((GrpcResponseException) ex).getHttpStatus());
            return Mono.just(new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST));
        }
        ErrorResponseData errorResponse = new ErrorResponseData("An error occurred. Please contact support.", HttpStatus.INTERNAL_SERVER_ERROR);
        return Mono.just(new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR));
    }

    @ExceptionHandler(DuplicatePricingCategoryException.class)
    public Mono<ResponseEntity<ErrorResponseData>> handleDuplicatePricingCategoryException(Exception ex) {
        log.error("{} -> message: {}", ex.getClass(), ex.getMessage(), ex);
        if (ex instanceof DuplicatePricingCategoryException) {
            ErrorResponseData errorResponse = new ErrorResponseData(ex.getMessage(), HttpStatus.BAD_REQUEST);
            return Mono.just(new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST));
        }
        ErrorResponseData errorResponse = new ErrorResponseData("An error occurred. Please contact support.", HttpStatus.INTERNAL_SERVER_ERROR);
        return Mono.just(new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR));
    }

    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<ErrorResponseData>> handleWebExchangeBindException(WebExchangeBindException ex) {
        log.error("{} -> message: {}", ex.getClass(), ex.getMessage(), ex);
        String errorsParsed = !ex.getFieldErrors().isEmpty()
                ? ex.getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .sorted()
                .collect(joining(" and "))
                : ex.getAllErrors().stream()
                .map(objectError -> objectError.getObjectName() + ": " + objectError.getDefaultMessage())
                .sorted()
                .collect(joining(" and "));

        ErrorResponseData errorResponse = new ErrorResponseData(errorsParsed, HttpStatus.BAD_REQUEST);
        return Mono.just(new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public Mono<ResponseEntity<ErrorResponseData>> handleConstraintViolationException(ConstraintViolationException ex) {
        log.error("{} -> message: {}", ex.getClass(), ex.getMessage(), ex);
        String errorsParsed = ex.getConstraintViolations().stream()
                .map(constraintViolation -> constraintViolation.getPropertyPath() + ": " + constraintViolation.getMessage())
                .sorted()
                .collect(joining(" and "));
        ErrorResponseData errorResponse = new ErrorResponseData(errorsParsed, HttpStatus.BAD_REQUEST);
        return Mono.just(new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST));
    }

    @ExceptionHandler(MetaAnalyticsException.class)
    Mono<ResponseEntity<ErrorResponseData>> handleMetaAnalyticsException(MetaAnalyticsException e) {
        log.error("[{}] -> message: [{}]", e.getClass(), e.getMessage(), e);

        return Mono.just(
                new ResponseEntity<>(
                        new ErrorResponseData(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR),
                        HttpStatus.INTERNAL_SERVER_ERROR));
    }

    @ExceptionHandler({UnmodifiablePriceException.class, PricingTierRangeException.class, CountryNotFoundException.class,
            PricingAlreadyScheduledForGivenPeriodException.class, EntityNotFoundException.class})
    Mono<ResponseEntity<ErrorResponseData>> handlePricingException(Exception e) {
        log.error("[{}] -> message: [{}]", e.getClass(), e.getMessage(), e);
        return Mono.just(
                new ResponseEntity<>(
                        new ErrorResponseData(e.getMessage(), HttpStatus.BAD_REQUEST),
                        HttpStatus.BAD_REQUEST));
    }
}
