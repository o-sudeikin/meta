package com.telxira.smsportal.meta.inbound.event;

import com.telxira.smsportal.meta.core.usecase.MessagesLastFetchTimeUpdateUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Slf4j
@Component
public class MetaHistoryMessagesFetchEventListener {
    private final MessagesLastFetchTimeUpdateUseCase messagesLastFetchTimeUpdateUseCase;

    @EventListener
    void handle(MetaHistoryMessageFetchEvent event) {
        log.info("Handling MetaHistoryMessageFetchEvent");
        messagesLastFetchTimeUpdateUseCase.setNowAsLastFetchTime(event.getAccountId(), event.getTargetId());
    }
}
