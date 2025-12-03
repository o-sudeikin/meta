package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.outbound.persistence.MetaAccountEntityRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class WebhookVerifier {

    // According to the documentation
    // https://developers.facebook.com/docs/graph-api/webhooks/getting-started
    // this value will always be set to subscribe.
    private final static String MODE = "subscribe";

    private final MetaAccountEntityRepository metaAccountEntityRepository;

    public boolean isValid(String mode, String verifyToken) {
        return MODE.equals(mode)
                && !metaAccountEntityRepository.findAllByWebhookVerifyToken(verifyToken)
                .isEmpty();
    }
}
