package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.MetaMessageLastFetchTime;
import com.telxira.smsportal.meta.core.require.MessageLastFetchTimeRepository;
import com.telxira.smsportal.meta.core.vo.AccountId;
import com.telxira.smsportal.meta.core.vo.TargetId;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class JpaMessageLastFetchTimeRepository implements MessageLastFetchTimeRepository {
    private final MessageLastFetchTimeEntityRepository repository;

    @Override
    public Optional<MetaMessageLastFetchTime> findByAccountIdAndTargetId(AccountId accountId, TargetId targetId) {
        return repository.findByAccountIdAndTargetId(accountId.value(), targetId.value());
    }

    @Override
    public List<MetaMessageLastFetchTime> findAllByAccountIdInWithAtLeastOneUnreadMessage(Set<AccountId> accountIdSet) {
        if (accountIdSet == null || accountIdSet.isEmpty()) {
            return Collections.emptyList();
        }

        var accountIds = accountIdSet.stream()
                .map(AccountId::value)
                .collect(Collectors.toSet());

        var specifications = new ArrayList<Specification<MetaMessageLastFetchTime>>();
        specifications.add(JpaMetaMessageLastFetchTimeSpecifications.byAccountIdIn(accountIds));
        specifications.add(JpaMetaMessageLastFetchTimeSpecifications.withAtLeastOneUnreadMessage());

        return repository.findAll(Specification.allOf(specifications));
    }

    @Override
    public void save(MetaMessageLastFetchTime metaMessageLastFetchTime) {
        repository.save(metaMessageLastFetchTime);
    }
}
