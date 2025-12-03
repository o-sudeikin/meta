package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageRepository;
import lombok.RequiredArgsConstructor;

import static org.apache.commons.lang3.StringUtils.isBlank;

@RequiredArgsConstructor
public class TrackingDataResolvingUseCase {

    private final MetaMessageRepository messageRepository;

    public String resolveTrackingData(MetaMessage message) {
        String metaMessageContextId = message.metaMessageContextId();
        if (isBlank(metaMessageContextId)) {
            return message.trackingData();
        }
        var contextMessage = messageRepository.findByMetaMessageId(metaMessageContextId);
        if (contextMessage.isEmpty() || isBlank(contextMessage.get().trackingData())) {
            return message.trackingData();
        }
        return resolveTrackingData(contextMessage.get());
    }
}
