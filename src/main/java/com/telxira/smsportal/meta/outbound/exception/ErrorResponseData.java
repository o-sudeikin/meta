package com.telxira.smsportal.meta.outbound.exception;

import lombok.Builder;
import org.springframework.http.HttpStatus;

@Builder
public record ErrorResponseData(
        String message,
        HttpStatus status
) {

    public static ErrorResponseData from(Exception ex) {
        return ErrorResponseData.builder()
                .message(ex.getMessage())
                .build();
    }

    public static ErrorResponseData from(MetaException ex) {
        return ErrorResponseData.builder()
                .message(ex.getMessage())
                .status(ex.getHttpStatus())
                .build();
    }

}
