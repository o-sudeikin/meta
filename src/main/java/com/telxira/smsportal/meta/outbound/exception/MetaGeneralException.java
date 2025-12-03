package com.telxira.smsportal.meta.outbound.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@RequiredArgsConstructor
@Getter
public class MetaGeneralException extends MetaException {

    private final String body;
    private final HttpStatus httpStatus;

    @Override
    public String getMessage() {
        return "Error during call to Meta service, http status: " + httpStatus + ", body: " + body;
    }
}
