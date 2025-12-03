package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.MessageDirection;
import com.telxira.smsportal.meta.core.require.IncomingMessageReadRepository;
import com.telxira.smsportal.meta.core.vo.AccountId;
import com.telxira.smsportal.meta.core.vo.TargetId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class JpaIncomingMessageReadRepository implements IncomingMessageReadRepository {
    private final MetaMessageEntityRepository repository;

    @Override
    public List<String> findMessageIdsCreatedAfterByTargetIdAndAccountId(Instant afterWhat, TargetId targetId, AccountId accountId) {
        var messages = repository.findByTarget_PhoneNumber_ExternalIdAndTarget_ExternalIdAndDirectionAndCreatedAtAfter(
                accountId.value(), targetId.value(), MessageDirection.INCOMING, afterWhat
        );

        return messages.stream().map(m -> m.getExternalId().toString()).collect(Collectors.toList());
    }
}
