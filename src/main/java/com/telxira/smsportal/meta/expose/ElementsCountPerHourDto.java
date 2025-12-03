package com.telxira.smsportal.meta.expose;

import com.telxira.smsportal.meta.core.model.message.CountedElementsPerDate;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record ElementsCountPerHourDto(
        LocalDate day,
        Integer hour,
        Integer countryCode,
        ConversationCategory category,
        Integer count
) {
    public static ElementsCountPerHourDto from(CountedElementsPerDate counted) {
        return ElementsCountPerHourDto.builder()
                .day(counted.getDate().toLocalDate())
                .hour(counted.getDate().getHour())
                .countryCode(counted.getCountryCode())
                .category(counted.getCategory())
                .count(counted.getCount())
                .build();
    }
}
