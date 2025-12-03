package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.core.model.MetaMessageRate;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;

import java.util.Optional;

public interface MetaMessageRateRepository {
    void save(MetaMessageRate metaMessageRate);
    Optional<MetaMessageRate> getRate(Long messageId);
    boolean existsForMetaMessage(MetaMessage metaMessage);
}
