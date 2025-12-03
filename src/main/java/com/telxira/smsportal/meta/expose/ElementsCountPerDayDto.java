package com.telxira.smsportal.meta.expose;

import com.telxira.smsportal.meta.core.model.message.CountedElementsPerDate;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record ElementsCountPerDayDto(
        LocalDate day,
        Integer countryCode,
        ConversationCategory category,
        Integer count
) {
    public static ElementsCountPerDayDto from(CountedElementsPerDate counted) {
        return ElementsCountPerDayDto.builder()
                .day(counted.getDate().toLocalDate())
                .countryCode(counted.getCountryCode())
                .category(counted.getCategory())
                .count(counted.getCount())
                .build();
    }
}
