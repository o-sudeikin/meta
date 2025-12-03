package com.telxira.smsportal.meta.core.model.message;

import com.telxira.smsportal.meta.core.usecase.RateMetaMessageUseCase;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PostUpdate;
import lombok.AllArgsConstructor;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@AllArgsConstructor
@Component
class MetaMessagePersistListener {
    private ApplicationContext applicationContext;

    @PostPersist
    public void onPostPersist(MetaMessage metaMessage) {
        var rateUseCase = applicationContext.getBean(RateMetaMessageUseCase.class);
        rateUseCase.rateMetaMessage(metaMessage);
    }
}
