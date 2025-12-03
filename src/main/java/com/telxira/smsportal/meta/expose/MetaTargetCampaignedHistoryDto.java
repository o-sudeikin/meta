package com.telxira.smsportal.meta.expose;

import com.telxira.smsportal.meta.core.model.ContactCampaignInfo;
import com.telxira.smsportal.meta.core.model.MetaTarget;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

import static java.time.temporal.ChronoUnit.HOURS;

@Builder
public record MetaTargetCampaignedHistoryDto(
        UUID id,
        String destination,
        String name,
        Instant lastReceivedMessageAt,
        Instant customerServiceWindowEnd,
        Boolean foundInContacts,
        Long contactId,
        Long campaignId,
        String campaignName
) {
    private static final int CUSTOMER_SERVICE_WINDOW_DURATION_IN_HOURS = 24;

    public static MetaTargetCampaignedHistoryDto from(MetaTarget target) {
        return MetaTargetCampaignedHistoryDto.builder()
                .id(target.externalId())
                .destination(target.destination())
                .lastReceivedMessageAt(target.lastMessageReceivedDate())
                .customerServiceWindowEnd(
                        target.lastMessageReceivedDate() != null
                                ? target.lastMessageReceivedDate().plus(CUSTOMER_SERVICE_WINDOW_DURATION_IN_HOURS, HOURS)
                                : null
                )
                .foundInContacts(false)
                .build();
    }

    public static MetaTargetCampaignedHistoryDto from(MetaTarget target, @NotNull ContactCampaignInfo campaignInfo) {
        return MetaTargetCampaignedHistoryDto.builder()
                .id(target.externalId())
                .destination(target.destination())
                .lastReceivedMessageAt(target.lastMessageReceivedDate())
                .customerServiceWindowEnd(
                        target.lastMessageReceivedDate() != null
                                ? target.lastMessageReceivedDate().plus(CUSTOMER_SERVICE_WINDOW_DURATION_IN_HOURS, HOURS)
                                : null
                )
                .foundInContacts(campaignInfo.foundInContacts())
                .contactId(campaignInfo.contactId())
                .name(campaignInfo.name())
                .campaignId(campaignInfo.campaignId())
                .campaignName(campaignInfo.campaignName())
                .build();
    }

}
