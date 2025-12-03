package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.core.model.message.MetaMessageStatus;

import java.util.List;

public interface MetaMessageStatusRepository {

    MetaMessageStatus save(MetaMessageStatus status);

    List<MetaMessageStatus> findAllByMessageId(Long messageId);
}
