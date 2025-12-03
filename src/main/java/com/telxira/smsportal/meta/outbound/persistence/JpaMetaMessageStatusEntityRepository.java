package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.message.MetaMessageStatus;
import com.telxira.smsportal.meta.core.require.MetaMessageStatusRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class JpaMetaMessageStatusEntityRepository implements MetaMessageStatusRepository {

    private final MetaMessageStatusEntityRepository repository;

    @Override
    public MetaMessageStatus save(MetaMessageStatus status) {
        return repository.save(status);
    }

    @Override
    public List<MetaMessageStatus> findAllByMessageId(Long messageId) {
        return repository.findAllByMessageId(messageId);
    }
}
