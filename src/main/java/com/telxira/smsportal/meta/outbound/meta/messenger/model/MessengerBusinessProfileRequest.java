package com.telxira.smsportal.meta.outbound.meta.messenger.model;

import com.telxira.smsportal.meta.outbound.meta.model.AuthorizedRequest;
import lombok.Builder;

@Builder
public record MessengerBusinessProfileRequest(
        String accessToken,
        String pageId
) implements AuthorizedRequest {
    // empty by design
}
