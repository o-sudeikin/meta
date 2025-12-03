package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.message.MetaMessageStatus;
import com.telxira.smsportal.meta.core.require.MetaMessageStatusRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ConfirmMarkMessageAsReadUseCase {

    private final MetaMessageStatusRepository statusRepository;
    private final UpdateRecentStatusUseCase updater;

    @Transactional
    public void updateStatus(MetaMessageStatus status) {
        statusRepository.save(status);
        updater.updateRecentStatus(status.message(), status.messageStatus(), status.details());
    }
}
