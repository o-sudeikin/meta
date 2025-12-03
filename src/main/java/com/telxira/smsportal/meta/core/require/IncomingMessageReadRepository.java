package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.core.vo.AccountId;
import com.telxira.smsportal.meta.core.vo.TargetId;

import java.time.Instant;
import java.util.List;

public interface IncomingMessageReadRepository {
    List<String> findMessageIdsCreatedAfterByTargetIdAndAccountId(Instant afterWhat, TargetId targetId, AccountId accountId);
}
