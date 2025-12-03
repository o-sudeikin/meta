package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.message.CampaignMessageStatistics;
import com.telxira.smsportal.meta.core.require.MetaMessageRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;

@RequiredArgsConstructor
public class CountMessageStatusUseCase {

    private final MetaMessageRepository messageRepository;

    public Flux<CampaignMessageStatistics> countByCampaignId(Long campaignId) {
        return Flux.fromIterable(messageRepository.countMessageStatusByCampaignId(campaignId));
    }

}
