package com.telxira.smsportal.meta.expose;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@Data
public class UserBalanceOverviewData {

    @Schema(description = "dailyStats", example = "{\"2023-01-01\": 50, \"2023-01-02\": 75}")
    private Map<LocalDate, Long> dailyStats;

    @Schema(description = "All conversations count", example = "1000")
    private Long allConversationCount = 0L;

    @Schema(description = "Authentication conversations count", example = "1000")
    private Long authenticationConversationCount = 0L;

    @Schema(description = "Marketing conversations count", example = "1000")
    private Long marketingConversationCount = 0L;

    @Schema(description = "Utility conversations count", example = "1000")
    private Long utilityConversationCount = 0L;

    @Schema(description = "Service conversations count", example = "1000")
    private Long serviceConversationCount = 0L;

    @Schema(description = "Total usage")
    private Long totalUsage = 0L;

    @Schema(description = "Balance")
    private BigDecimal balance = BigDecimal.ZERO;

    @Schema(description = "Revenue")
    private BigDecimal revenue = BigDecimal.ZERO;

    public UserBalanceOverviewData(StatisticsCountFilters statisticsCountFilters){
        dailyStats = prepareBaseMap(statisticsCountFilters);
    }

    public UserBalanceOverviewData subtract(UserBalanceOverviewData userBalanceOverviewData)  {
        this.setRevenue(this.getRevenue().add(userBalanceOverviewData.getRevenue()));
        this.setBalance(this.getBalance().add(userBalanceOverviewData.getBalance()));
        this.setTotalUsage(this.getTotalUsage() + userBalanceOverviewData.getTotalUsage());
        this.setAuthenticationConversationCount(this.getAuthenticationConversationCount() + userBalanceOverviewData.getAuthenticationConversationCount());
        this.setMarketingConversationCount(this.getMarketingConversationCount() + userBalanceOverviewData.getMarketingConversationCount());
        this.setUtilityConversationCount(this.getMarketingConversationCount() + userBalanceOverviewData.getUtilityConversationCount());
        this.setServiceConversationCount(this.getMarketingConversationCount() + userBalanceOverviewData.getServiceConversationCount());
        this.setAllConversationCount(this.getAllConversationCount() + userBalanceOverviewData.getAllConversationCount());
        this.setDailyStats(merge(this.getDailyStats(), userBalanceOverviewData.getDailyStats()));
        return this;
    }

    private Map<LocalDate, Long> merge (Map<LocalDate, Long> dailyStats1, Map<LocalDate, Long> dailyStats2) {
        Map<LocalDate, Long> merged = new HashMap<>();
        dailyStats1.forEach((k, v) -> {
            Long l = dailyStats2.get(k);
            merged.put(k, v + l);
        });
        return merged;
    }


    public static Map<LocalDate, Long> prepareBaseMap(StatisticsCountFilters statisticsCountFilters){
        long daysBetween = ChronoUnit.DAYS.between(statisticsCountFilters.getInstanceFrom(), statisticsCountFilters.getInstanceTo());
        LinkedHashMap<LocalDate, Long> baseMap = new LinkedHashMap<>();
        for (long i = 0; i < daysBetween + 1; i++){
            baseMap.put(statisticsCountFilters.getFrom().plusDays(i), 0L);
        }
        return baseMap;
    }

}
