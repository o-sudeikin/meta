package com.telxira.smsportal.meta.outbound.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.UUID;

@Getter
public abstract class MetaException extends RuntimeException {
    public String uuid = UUID.randomUUID().toString();

    public String getClassName() {
        return this.getClass().getSimpleName();
    }

    public abstract HttpStatus getHttpStatus();
}
