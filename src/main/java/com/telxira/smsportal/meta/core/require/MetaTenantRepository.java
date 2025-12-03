package com.telxira.smsportal.meta.core.require;


import com.telxira.smsportal.meta.core.model.MetaTenant;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MetaTenantRepository {

    Optional<MetaTenant> findByExternalId(UUID externalId);

    MetaTenant save(MetaTenant data);

    void deleteByExternalId(UUID externalId);

    List<MetaTenant> findAll();

    boolean existsByExternalId(UUID externalId);
}
