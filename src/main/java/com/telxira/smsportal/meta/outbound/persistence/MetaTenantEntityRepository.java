package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.MetaTenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface MetaTenantEntityRepository
        extends JpaRepository<MetaTenant, Long> {

    Optional<MetaTenant> findByExternalId(UUID customerUuid);

    void deleteByExternalId(UUID customerUuid);

    boolean existsByExternalId(UUID customerUuid);
}