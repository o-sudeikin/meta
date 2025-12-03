package com.telxira.smsportal.meta.expose;

import com.telxira.smsportal.meta.core.model.MessageDirection;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import lombok.Builder;

import java.time.Instant;

@Builder
public record MessageCampaignStatusLogDto(String id,
                                          String metaMessageId,
                                          MessageDirection direction,
                                          Integer numParts,
                                          MessageType type,
                                          MetaMessageHistoryDto.MessageHistoryContentDto message,
                                          StatusType status,
                                          Instant createdAt,
                                          Long createdAtTimestamp,
                                          Instant updatedAt,
                                          Long updatedAtTimestamp,
                                          String statusDetails,
                                          String phoneNumber,
                                          String fallbackStatus) {
}
