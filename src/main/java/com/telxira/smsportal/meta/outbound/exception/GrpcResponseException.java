package com.telxira.smsportal.meta.outbound.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class GrpcResponseException extends RuntimeException {
    private final HttpStatus httpStatus;

    public GrpcResponseException(String message, HttpStatus httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }
}
