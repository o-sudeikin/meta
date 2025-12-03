package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.MetaMessageLastFetchTime;
import com.telxira.smsportal.meta.core.require.IncomingMessageReadRepository;
import com.telxira.smsportal.meta.core.require.MessageLastFetchTimeRepository;
import com.telxira.smsportal.meta.core.vo.AccountId;
import com.telxira.smsportal.meta.core.vo.TargetId;
import com.telxira.smsportal.meta.expose.UnreadMessageCountDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@RequiredArgsConstructor
@Component
public class UnreadMessagesCounterGetUseCase {
    private final MessageLastFetchTimeRepository messageLastFetchTimeRepository;
    private final IncomingMessageReadRepository incomingMessageReadRepository;

    public UnreadMessageCountDTO findUnreadMessagesCounter(AccountId accountId, TargetId targetId) {
        var lastFetchTime = messageLastFetchTimeRepository.findByAccountIdAndTargetId(accountId, targetId)
                .map(MetaMessageLastFetchTime::getLastFetchTime)
                .orElse(Instant.now().minus(Duration.ofDays(30)));

        var messageIds = incomingMessageReadRepository.findMessageIdsCreatedAfterByTargetIdAndAccountId(lastFetchTime, targetId, accountId);

        return UnreadMessageCountDTO
                .builder()
                .messages(messageIds)
                .accountId(accountId.value().toString())
                .targetId(targetId.value().toString())
                .build();
    }
}
