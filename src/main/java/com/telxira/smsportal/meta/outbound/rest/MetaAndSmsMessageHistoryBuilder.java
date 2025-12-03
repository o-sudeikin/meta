package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.meta.core.model.MessageDirection;
import com.telxira.smsportal.meta.core.model.SmsCampaignStatus;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageHistoryContentBuilder;
import com.telxira.smsportal.meta.expose.MessageCampaignStatusLogDto;
import com.telxira.smsportal.meta.expose.MetaMessageHistoryDto;
import com.telxira.smsportal.meta.expose.StatusType;
import com.telxira.smsportal.meta.expose.typed.MetaTextMessageHistoryContentDto;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@RequiredArgsConstructor
public class MetaAndSmsMessageHistoryBuilder {

    private final List<MetaMessageHistoryContentBuilder> contentBuilders;

    public MessageCampaignStatusLogDto buildMetaAndSmsMessage(List<SmsCampaignStatus> smsCampaignStatuses,
                                                              MetaMessage message) {
        String phoneNumber = message.target().metaDestination().destination();
        String fallbackStatus = smsCampaignStatuses.stream()
                .filter(status -> phoneNumber.equals(status.phoneNumber()))
                .map(SmsCampaignStatus::status)
                .findFirst()
                .orElse(null);

        return MessageCampaignStatusLogDto.builder()
                .id(String.valueOf(message.externalId()))
                .phoneNumber(phoneNumber)
                .metaMessageId(message.metaMessageId())
                .direction(message.direction())
                .type(message.messageType())
                .message(buildContent(message))
                .status(message.recentStatus())
                .createdAt(message.createdAt())
                .createdAtTimestamp(message.createdAt().toEpochMilli())
                .updatedAt(message.updatedAt())
                .updatedAtTimestamp(message.updatedAt().toEpochMilli())
                .statusDetails(message.statusDetails())
                .fallbackStatus(fallbackStatus)
                .build();
    }

    public MessageCampaignStatusLogDto buildSmsOnlyDto(SmsCampaignStatus sms) {
        MetaTextMessageHistoryContentDto textContentDto = MetaTextMessageHistoryContentDto.builder()
                .text(sms.message())
                .build();

        return MessageCampaignStatusLogDto.builder()
                .id(sms.sender())
                .phoneNumber(sms.phoneNumber())
                .metaMessageId("")
                .direction(MessageDirection.OUTGOING)
                .type(MessageType.TEXT)
                .message(textContentDto)
                .status(null)
                .numParts(sms.numParts())
                .fallbackStatus(sms.status())
                .createdAt(sms.createdAt())
                .createdAtTimestamp(sms.createdAt().toEpochMilli())
                .updatedAt(null)
                .updatedAtTimestamp(null)
                .statusDetails("")
                .build();
    }


    @SneakyThrows
    private MetaMessageHistoryDto.MessageHistoryContentDto buildContent(MetaMessage message) {
        var builder = contentBuilders.stream().filter(it -> it.accept(message)).findFirst();
        if (builder.isPresent()) {
            return builder.get().buildContent(message);
        } else {
            log.warn("Cannot build message history content: {}", message);
            return null;
        }
    }

}
