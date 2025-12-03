package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.MetaMessageRate;
import org.springframework.data.repository.Repository;

import java.util.Optional;

@org.springframework.stereotype.Repository
public interface MetaMessageRateEntityRepository extends Repository<MetaMessageRate, Long> {
    void save(MetaMessageRate metaMessageRate);
    boolean existsByMessageId(Long metaMessageId);
    Optional<MetaMessageRate> findByMessageId(Long messageId);
}
