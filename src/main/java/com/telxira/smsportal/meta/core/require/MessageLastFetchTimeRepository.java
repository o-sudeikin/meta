package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.core.model.MetaMessageLastFetchTime;
import com.telxira.smsportal.meta.core.vo.AccountId;
import com.telxira.smsportal.meta.core.vo.TargetId;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface MessageLastFetchTimeRepository {
    Optional<MetaMessageLastFetchTime> findByAccountIdAndTargetId(AccountId accountId, TargetId targetId);
    List<MetaMessageLastFetchTime> findAllByAccountIdInWithAtLeastOneUnreadMessage(Set<AccountId> accountIdSet);
    void save(MetaMessageLastFetchTime metaMessageLastFetchTime);
}
