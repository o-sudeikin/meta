package com.telxira.smsportal.pricing.adapter.outbound.exception;

import com.telxira.smsportal.meta.outbound.exception.ErrorResponseData;
import com.telxira.smsportal.pricing.core.model.PricingAlreadyScheduledForGivenPeriodException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import reactor.core.publisher.Mono;

@Slf4j
@RestControllerAdvice
@Order(1)
public class PricingGlobalExceptionHandler {

    @ExceptionHandler(PricingAlreadyScheduledForGivenPeriodException.class)
    public Mono<ResponseEntity<ErrorResponseData>> handlePricingAlreadyScheduledException(
            PricingAlreadyScheduledForGivenPeriodException ex) {
        log.error("{} -> message: {}", ex.getClass(), ex.getMessage(), ex);
        ErrorResponseData errorResponse =
                new ErrorResponseData(ex.getMessage(), HttpStatus.BAD_REQUEST);
        return Mono.just(ResponseEntity.badRequest().body(errorResponse));
    }
}
