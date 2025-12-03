package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.MetaMessageLastFetchTime;
import com.telxira.smsportal.meta.core.model.MetaMessageLastFetchTimeId;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.Repository;

import java.util.Optional;
import java.util.UUID;

public interface MessageLastFetchTimeEntityRepository extends Repository<MetaMessageLastFetchTime, MetaMessageLastFetchTimeId>, JpaSpecificationExecutor<MetaMessageLastFetchTime> {
    Optional<MetaMessageLastFetchTime> findByAccountIdAndTargetId(UUID accountId, UUID targetId);
    void save(MetaMessageLastFetchTime metaMessageLastFetchTime);
    long count();
    void deleteAll();
}
