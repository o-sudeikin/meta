package com.telxira.smsportal.meta.expose;

import com.telxira.smsportal.meta.core.model.message.CountedElements;
import lombok.Builder;

@Builder
public record ConversationsCountDto(
        Integer countryCode,
        ConversationCategory category,
        Integer count
) {
    public static ConversationsCountDto from(CountedElements counted) {
        return ConversationsCountDto.builder()
                .countryCode(counted.getCountryCode())
                .category(counted.getCategory())
                .count(counted.getCount())
                .build();
    }
}
