package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.ContactCampaignInfo;
import com.telxira.smsportal.meta.core.model.MetaTarget;
import com.telxira.smsportal.meta.core.require.ContactCampaignInfoPullService;
import com.telxira.smsportal.meta.core.require.MetaTargetRepository;
import com.telxira.smsportal.meta.expose.MetaTargetCampaignedHistoryDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Mono;

import java.util.*;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class GetMessageHistoryWithCampaignUseCase {

    private final MetaTargetRepository targetRepository;
    private final ContactCampaignInfoPullService contactCampaignInfoPullService;

    public Mono<Page<MetaTargetCampaignedHistoryDto>> findTargetsWithCampaignInfoOrderedByLastActivityDesc(UUID customerUuid,
                                                                                                           UUID phoneNumberExternalId,
                                                                                                           Pageable pageable) {
        Page<MetaTarget> targets = targetRepository.findAllByAccountExternalIdOrderByLastActivityDesc(phoneNumberExternalId, pageable);
        Set<String> destinations = targets.stream()
                .map(MetaTarget::destination)
                .collect(Collectors.toSet());

        List<ContactCampaignInfo> contactCampaignInfoList = contactCampaignInfoPullService.retrieveContactCampaignInfo(customerUuid, destinations);

        List<MetaTargetCampaignedHistoryDto> resultList = targets.stream()
                .map(metaTarget -> {
                    Optional<ContactCampaignInfo> contactCampaignInfo = contactCampaignInfoList.stream()
                            .filter(info -> info.number().equals(metaTarget.destination()))
                            .findFirst();
                    return contactCampaignInfo
                            .map(info -> MetaTargetCampaignedHistoryDto.from(metaTarget, info))
                            .orElseGet(() -> MetaTargetCampaignedHistoryDto.from(metaTarget));

                })
                .sorted((o1, o2) -> {
                    if (o1.lastReceivedMessageAt() != null && o2.lastReceivedMessageAt() != null) {
                        return o2.lastReceivedMessageAt().compareTo(o1.lastReceivedMessageAt());
                    }
                    return Integer.compare(o1.hashCode(), o2.hashCode());
                })
                .toList();

        return Mono.just(new PageImpl<>(resultList, pageable, targets.getTotalElements()));
    }


}
