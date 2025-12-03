package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.message.CountedElements;
import com.telxira.smsportal.meta.core.model.message.CountedElementsPerDate;
import com.telxira.smsportal.meta.core.require.MetaMessageRepository;
import com.telxira.smsportal.meta.expose.StatisticsCountFilters;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;

import java.util.UUID;

@RequiredArgsConstructor
public class CountMessagesUseCase {

    private final MetaMessageRepository messageRepository;

    public Flux<CountedElementsPerDate> countMessagesPerHour(
            UUID accountExternalId, StatisticsCountFilters filters
    ) {
        return Flux.fromIterable(messageRepository.countOutgoingDeliveredMessagesPerHour(accountExternalId, filters));
    }

    public Flux<CountedElements> countMessages(
            String businessAccountId, StatisticsCountFilters filters
    ) {
        return Flux.fromIterable(messageRepository.countMessages(businessAccountId, filters));
    }
}
