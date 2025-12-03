package com.telxira.smsportal.meta.outbound.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@Getter
@RequiredArgsConstructor
@ResponseStatus(value = HttpStatus.BAD_REQUEST, reason = "Validation error")
public class MetaValidationException extends MetaException {

    private final String className;
    private final String targetUuid;
    private static final HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

    @Override
    public String getMessage() {
        return className + " with id: " + targetUuid + " validation failed. Error uuid: " + uuid;
    }

    @Override
    public HttpStatus getHttpStatus() {
        return HttpStatus.BAD_REQUEST;
    }
}
