package com.telxira.smsportal.meta.outbound.meta;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.SendMessageErrorResponse;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import reactivefeign.publisher.retry.OutOfRetriesException;

import static com.telxira.smsportal.meta.outbound.meta.whatsapp.model.SendMessageErrorResponse.ErrorInfo.error;

@RequiredArgsConstructor
public class MetaFeignExceptionHandler {

    private final ObjectMapper metaObjectMapper;

    public SendMessageErrorResponse.ErrorInfo extractError(OutOfRetriesException e) {
        if (e.getCause() instanceof FeignException feignException) {
            return extractError(feignException);
        }
        return error(e.getMessage());
    }

    @SneakyThrows
    private SendMessageErrorResponse.ErrorInfo extractError(FeignException e) {
        String jsonResponse = e.contentUTF8();
        return !jsonResponse.isBlank()
                ? metaObjectMapper.readValue(jsonResponse, SendMessageErrorResponse.class).getError()
                : error(e.getMessage());
    }
}
