package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.MetaTarget;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageRepository;
import com.telxira.smsportal.meta.core.require.MetaTargetRepository;
import com.telxira.smsportal.meta.expose.MessageSearchCriteria;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class GetMessageHistoryUseCase {

    private final MetaTargetRepository targetRepository;
    private final MetaMessageRepository messageRepository;

    public Mono<Page<MetaTarget>> findTargetsForAccount(UUID accountExternalId, Pageable pageable) {
        return Mono.just(targetRepository.findAllByAccountExternalId(accountExternalId, pageable));
    }

    public Mono<List<MetaTarget>> findAllTargetsForAccountOrderByLastActivityDesc(UUID accountExternalId) {
        return Mono.just(targetRepository.findAllByAccountExternalIdOrderByLastActivityDesc(accountExternalId));
    }

    public Mono<Page<? extends MetaMessage>> findMessagesForTarget(UUID accountExternalId, UUID targetExternalId, MessageSearchCriteria criteria, Pageable pageable) {
        return Mono.just(messageRepository.findByExternalIds(accountExternalId, targetExternalId, criteria, pageable));
    }

    public Mono<Slice<? extends MetaMessage>> findMessagesForCampaignId(Long campaignId, Pageable pageable) {
        return Mono.just(messageRepository.findByCampaignId(campaignId, pageable));
    }
}
