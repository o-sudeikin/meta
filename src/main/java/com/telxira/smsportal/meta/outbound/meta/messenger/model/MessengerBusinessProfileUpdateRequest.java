package com.telxira.smsportal.meta.outbound.meta.messenger.model;

import com.telxira.smsportal.meta.outbound.meta.model.AuthorizedRequest;
import lombok.Builder;

@Builder
public record MessengerBusinessProfileUpdateRequest(
        String pageId,
        String accessToken,
        MessengerBusinessProfileData messengerBusinessProfileData
) implements AuthorizedRequest {
    // empty by design
}
