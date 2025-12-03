package com.telxira.smsportal.meta.expose;

import com.telxira.smsportal.meta.outbound.meta.messenger.model.MessengerBusinessUpdateProfileResponse;

public record MessengerBusinessProfileUpdateResponseDto(
        boolean success
) {
    public static MessengerBusinessProfileUpdateResponseDto from(MessengerBusinessUpdateProfileResponse response) {
        return new MessengerBusinessProfileUpdateResponseDto(response.success());
    }
}
