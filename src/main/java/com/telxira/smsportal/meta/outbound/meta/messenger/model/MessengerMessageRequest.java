package com.telxira.smsportal.meta.outbound.meta.messenger.model;

import com.telxira.smsportal.meta.outbound.meta.model.AuthorizedRequest;
import lombok.Builder;

@Builder
public record MessengerMessageRequest(
        String accessToken,
        String senderId,
        MessengerAndInstagramMessageBody message
) implements AuthorizedRequest {
    @Override
    public String toString() {
        return "MessengerMessageRequest{" +
                "accessToken='" + accessToken() + '\'' +
                ", senderId='" + senderId() + '\'' +
                ", message=" + message() +
                '}';
    }
}
