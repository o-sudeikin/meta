package com.telxira.smsportal.meta.expose.statistics;

import com.telxira.smsportal.meta.core.model.message.CountedElementsPerDate;
import com.telxira.smsportal.meta.expose.ConversationCategory;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
@Data
public class MessagesStatisticsWithPrice {
    private LocalDate date;
    private ConversationCategory messageType;
    private Integer countryCode;
    private Integer count;
    private BigDecimal price;

    public static MessagesStatisticsWithPrice from(CountedElementsPerDate stats, BigDecimal price) {
        return MessagesStatisticsWithPrice.builder()
                .date(stats.getDate().toLocalDate())
                .countryCode(stats.getCountryCode())
                .messageType(stats.getCategory())
                .count(stats.getCount())
                .price(price)
                .build();
    }
}
