package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.MetaMessageLastFetchTime;
import com.telxira.smsportal.meta.core.require.MessageLastFetchTimeRepository;
import com.telxira.smsportal.meta.core.vo.AccountId;
import com.telxira.smsportal.meta.core.vo.TargetId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class MessagesLastFetchTimeUpdateUseCase {
    private final MessageLastFetchTimeRepository lastFetchTimeRepository;

    public void setNowAsLastFetchTime(AccountId accountId, TargetId targetId) {
        var lastFetchTime = lastFetchTimeRepository
                .findByAccountIdAndTargetId(accountId, targetId)
                .orElseGet(() -> MetaMessageLastFetchTime.of(accountId, targetId));
        lastFetchTime.setNowAsFetchTime();
        lastFetchTimeRepository.save(lastFetchTime);
    }
}
