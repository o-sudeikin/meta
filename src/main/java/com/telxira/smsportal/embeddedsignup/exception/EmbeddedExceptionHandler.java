package com.telxira.smsportal.embeddedsignup.exception;

import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(2)
public class EmbeddedExceptionHandler {

    @ExceptionHandler(WhatsappSignupException.class)
    public ResponseEntity<WhatsappErrorResponse> handleWhatsappSignupException(WhatsappSignupException ex) {
        return ResponseEntity.badRequest()
                .body(new WhatsappErrorResponse("Embedded signup failed: " + ex.getMessage()));
    }

    @ExceptionHandler(NotCompleteRegistrationException.class)
    public ResponseEntity<NotFullProcessResponse> handleNotCompleteRegistrationException(NotCompleteRegistrationException ex) {
        return ResponseEntity.ok()
                .body(new NotFullProcessResponse(ex.getMessage()));
    }
}
