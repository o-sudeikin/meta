package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.MetaMessageRate;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageRateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
class JpaMetaMessageRateEntityRepository implements MetaMessageRateRepository {
    private final MetaMessageRateEntityRepository rateRepository;

    @Override
    public void save(MetaMessageRate metaMessageRate) {
        rateRepository.save(metaMessageRate);
    }

    @Override
    public Optional<MetaMessageRate> getRate(Long messageId) {
        return rateRepository.findByMessageId(messageId);
    }

    @Override
    public boolean existsForMetaMessage(MetaMessage metaMessage) {
        return rateRepository.existsByMessageId(metaMessage.id());
    }
}
