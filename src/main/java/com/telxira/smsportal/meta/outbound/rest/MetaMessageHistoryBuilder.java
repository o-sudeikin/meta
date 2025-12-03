package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageHistoryContentBuilder;
import com.telxira.smsportal.meta.expose.MetaMessageHistoryDto;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Slf4j
@RequiredArgsConstructor
public class MetaMessageHistoryBuilder {

    private final List<MetaMessageHistoryContentBuilder> contentBuilders;

    public MetaMessageHistoryDto buildMessage(MetaMessage message) {
        return MetaMessageHistoryDto.builder()
                .id(message.externalId())
                .phoneNumber(message.target().metaDestination().destination())
                .metaMessageId(message.metaMessageId())
                .direction(message.direction())
                .type(message.messageType())
                .message(buildContent(message))
                .status(message.recentStatus())
                .createdAt(message.createdAt())
                .createdAtTimestamp(Optional.ofNullable(message.createdAt()).map(Instant::toEpochMilli).orElse(null))
                .updatedAt(message.updatedAt())
                .updatedAtTimestamp(Optional.ofNullable(message.updatedAt()).map(Instant::toEpochMilli).orElse(null))
                .statusDetails(message.statusDetails())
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
