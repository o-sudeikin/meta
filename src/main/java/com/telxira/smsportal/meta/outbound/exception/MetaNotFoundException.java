package com.telxira.smsportal.meta.outbound.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@Getter
@RequiredArgsConstructor
@ResponseStatus(value = HttpStatus.NOT_FOUND, reason = "Not found")
public class MetaNotFoundException extends MetaException {

    private final String className;
    private final String targetUuid;
    private final String param;

    public MetaNotFoundException(String className, String targetUuid) {
        this.className = className;
        this.targetUuid = targetUuid;
        this.param = null;
    }

    @Override
    public String getMessage() {
        return className + " with " + (param != null ? param : "id") + ": " + targetUuid + " notFound. Error uuid: " + uuid;
    }

    @Override
    public HttpStatus getHttpStatus() {
        return HttpStatus.NOT_FOUND;
    }
}
