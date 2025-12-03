package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.MetaDestination;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.MetaTarget;
import com.telxira.smsportal.meta.core.require.MetaTargetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class JpaMetaTargetEntityRepository implements MetaTargetRepository {

    private final MetaTargetEntityRepository repository;

    @Override
    public Optional<MetaTarget> findByPhoneNumberAndDestination(MetaPhoneNumber phoneNumber, MetaDestination destination) {
        return repository.findByPhoneNumberIdAndMetaDestination_Destination(phoneNumber.id(), destination.destination());
    }

    @Override
    public Page<MetaTarget> findAllByAccountExternalId(UUID accountExternalId, Pageable pageable) {
        return repository.findAllByPhoneNumberExternalId(accountExternalId, pageable);
    }

    @Override
    public List<MetaTarget> findAllByAccountExternalIdOrderByLastActivityDesc(UUID accountExternalId) {
        return repository.findAllByPhoneNumber_ExternalIdOrderByLastActivityDesc(accountExternalId);
    }

    @Override
    public Page<MetaTarget> findAllByAccountExternalIdOrderByLastActivityDesc(UUID accountExternalId, Pageable pageable) {
        return repository.findAllByPhoneNumber_ExternalIdOrderByLastActivityDesc(accountExternalId, pageable);
    }

    @Override
    public MetaTarget update(MetaTarget target) {
        return repository.save(target);
    }

    @Override
    public Optional<MetaTarget> findByAccountExternalIdAndExternalId(UUID accountExternalId, UUID externalId) {
        return repository.findByPhoneNumber_ExternalIdAndExternalId(accountExternalId, externalId);
    }

    @Override
    public void deleteByAccountExternalIdAndExternalId(UUID accountId, UUID externalId) {
        repository.deleteByPhoneNumber_ExternalIdAndExternalId(accountId, externalId);
    }
}
