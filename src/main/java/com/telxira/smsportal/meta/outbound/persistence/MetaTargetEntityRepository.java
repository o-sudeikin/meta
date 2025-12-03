package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.MetaTarget;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MetaTargetEntityRepository
        extends JpaRepository<MetaTarget, Long> {

    Optional<MetaTarget> findByPhoneNumberIdAndMetaDestination_Destination(Long accountId, String destination);

    Page<MetaTarget> findAllByPhoneNumberExternalId(UUID accountExternalId, Pageable pageable);

    List<MetaTarget> findAllByPhoneNumber_ExternalIdOrderByLastActivityDesc(UUID accountExternalId);

    Page<MetaTarget> findAllByPhoneNumber_ExternalIdOrderByLastActivityDesc(UUID accountExternalId, Pageable pageable);

    Optional<MetaTarget> findByPhoneNumber_ExternalIdAndExternalId(UUID accountExternalId, UUID externalId);

    void deleteByPhoneNumber_ExternalIdAndExternalId(UUID accountExternalId, UUID externalId);
}

