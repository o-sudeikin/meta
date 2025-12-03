package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.SmsCampaignStatus;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.require.SmsCampaignLogGrpcRepository;
import com.telxira.smsportal.meta.expose.MessageCampaignStatusLogDto;
import com.telxira.smsportal.meta.outbound.rest.MetaAndSmsMessageHistoryBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class SmsAndCampaignStatusesUseCase {

    private final SmsCampaignLogGrpcRepository smsCampaignStatusesGrpcRepository;
    private final MetaAndSmsMessageHistoryBuilder metaAndSmsMessageHistoryBuilder;

    public Slice<MessageCampaignStatusLogDto> getSmsAndMetaCampaignStatusesLogs(Long campaignId,
                                                                                Slice<? extends MetaMessage> page) {
        List<String> phoneNumbers = page.getContent().stream()
                .map(message -> message.target().metaDestination().destination())
                .toList();
        List<SmsCampaignStatus> smsCampaignStatuses = smsCampaignStatusesGrpcRepository.retrieveSmsCampaignStatuses(
                campaignId, phoneNumbers);

        List<MessageCampaignStatusLogDto> metaResults = page.getContent().stream()
                .map(message -> metaAndSmsMessageHistoryBuilder
                        .buildMetaAndSmsMessage(smsCampaignStatuses, message))
                .toList();

        Set<String> metaPhoneSet = new HashSet<>(phoneNumbers);
        List<SmsCampaignStatus> orphanedSms = smsCampaignStatuses.stream()
                .filter(sms -> !metaPhoneSet.contains(sms.phoneNumber()))
                .toList();

        List<MessageCampaignStatusLogDto> smsOnlyResults = orphanedSms.stream()
                .map(metaAndSmsMessageHistoryBuilder::buildSmsOnlyDto)
                .toList();

        List<MessageCampaignStatusLogDto> allResults = new ArrayList<>(metaResults);
        allResults.addAll(smsOnlyResults);

        return new SliceImpl<>(allResults, page.getPageable(), page.hasNext());
    }

}
