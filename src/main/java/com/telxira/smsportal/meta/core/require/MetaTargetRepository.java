package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.core.model.MetaDestination;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.MetaTarget;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MetaTargetRepository {

    Optional<MetaTarget> findByPhoneNumberAndDestination(MetaPhoneNumber account, MetaDestination destination);

    Page<MetaTarget> findAllByAccountExternalId(UUID accountExternalId, Pageable pageable);

    List<MetaTarget> findAllByAccountExternalIdOrderByLastActivityDesc(UUID accountExternalId);

    Page<MetaTarget> findAllByAccountExternalIdOrderByLastActivityDesc(UUID accountExternalId, Pageable pageable);

    Optional<MetaTarget> findByAccountExternalIdAndExternalId(UUID accountExternalId, UUID externalId);

    void deleteByAccountExternalIdAndExternalId(UUID accountId, UUID externalId);

    MetaTarget update(MetaTarget target);
}
