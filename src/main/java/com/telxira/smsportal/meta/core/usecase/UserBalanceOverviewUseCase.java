package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.WhatsappPriceListMonthlyFee;
import com.telxira.smsportal.meta.core.model.message.CountedElementsPerDate;
import com.telxira.smsportal.meta.core.model.message.CountedElementsPerDateWithoutCountryCode;
import com.telxira.smsportal.meta.core.require.MetaMessageRepository;
import com.telxira.smsportal.meta.core.service.TenantService;
import com.telxira.smsportal.meta.core.usecase.tenancy.MetaAccountUseCase;
import com.telxira.smsportal.meta.core.util.PriceUtil;
import com.telxira.smsportal.meta.expose.ConversationCategory;
import com.telxira.smsportal.meta.expose.StatisticsCountFilters;
import com.telxira.smsportal.meta.expose.UserBalanceOverviewData;
import com.telxira.smsportal.meta.expose.WhatsappPriceListData;
import com.telxira.smsportal.meta.expose.statistics.MessagesStatisticsWithPrice;
import com.telxira.smsportal.meta.outbound.persistence.WhatsappPriceListMonthlyFeeEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static com.telxira.smsportal.meta.expose.UserBalanceOverviewData.prepareBaseMap;

@RequiredArgsConstructor
@Component
public class UserBalanceOverviewUseCase {

    private final MetaMessageRepository messageRepository;
    private final PriceListUseCase priceListUseCase;
    private final WhatsappPriceListMonthlyFeeEntityRepository monthlyFeeEntityRepository;
    private final TenantService tenantService;

    public UserBalanceOverviewData getBalanceOverviewStatistics(UUID businessAccountId, StatisticsCountFilters statisticsCountFilters) {
        List<CountedElementsPerDateWithoutCountryCode> countedElementsPerDates =
                messageRepository.countConversationsPerDayWithoutCountryCode(businessAccountId, statisticsCountFilters);
        List<MessagesStatisticsWithPrice> statsWithPrices = getStatsWithPrices(businessAccountId, statisticsCountFilters);

        long marketingConversationCount = count(countedElementsPerDates, ConversationCategory.MARKETING);
        long utilityConversationCount = count(countedElementsPerDates, ConversationCategory.UTILITY);
        long serviceConversationCount = count(countedElementsPerDates, ConversationCategory.SERVICE);
        long authenticationConversationCount = count(countedElementsPerDates, ConversationCategory.AUTHENTICATION);
        long totalUsage = marketingConversationCount + utilityConversationCount + serviceConversationCount + authenticationConversationCount;
        UserBalanceOverviewData userBalanceOverviewData = new UserBalanceOverviewData(statisticsCountFilters);
        userBalanceOverviewData.setRevenue(calculateBalance(statsWithPrices));
        userBalanceOverviewData.setBalance(calculateBalance(statsWithPrices));
        userBalanceOverviewData.setTotalUsage(totalUsage);
        userBalanceOverviewData.setAuthenticationConversationCount(authenticationConversationCount);
        userBalanceOverviewData.setMarketingConversationCount(marketingConversationCount);
        userBalanceOverviewData.setServiceConversationCount(serviceConversationCount);
        userBalanceOverviewData.setUtilityConversationCount(utilityConversationCount);
        userBalanceOverviewData.setAllConversationCount(totalUsage);
        userBalanceOverviewData.setDailyStats(fillCount(prepareBaseMap(statisticsCountFilters), statsWithPrices));
        return userBalanceOverviewData;
    }

    private List<MessagesStatisticsWithPrice> getStatsWithPrices(UUID externalTenantId, StatisticsCountFilters statisticsCountFilters) {
        Long tenantId = tenantService.getByExternalId(externalTenantId).getId();
        List<CountedElementsPerDate> messagesStatistics = messageRepository.countConversationsPerDayByTenant(externalTenantId, statisticsCountFilters);
        List<WhatsappPriceListData> priceList = priceListUseCase.getPriceList(tenantId);
        WhatsappPriceListMonthlyFee monthlyFee = monthlyFeeEntityRepository.findByTenantId(tenantId);
        return messagesStatistics.stream().map(t -> merge(t, priceList, monthlyFee)).toList();
    }

    private MessagesStatisticsWithPrice merge(
            CountedElementsPerDate msgStats,
            List<WhatsappPriceListData> priceList,
            WhatsappPriceListMonthlyFee monthlyFee) {
        return MessagesStatisticsWithPrice.from(
                msgStats,
                PriceUtil.findPriceByTypeAndDirection(
                        msgStats.getCategory(),
                        msgStats.getCountryCode(),
                        priceList,
                        monthlyFee)
        );
    }

    private Map<LocalDate, Long> fillCount(Map<LocalDate, Long> mapToFill, List<MessagesStatisticsWithPrice> statsWithPrices) {
        for (MessagesStatisticsWithPrice stats : statsWithPrices) {
            Long dailyCount = mapToFill.get(stats.getDate());
            dailyCount += stats.getCount();
            mapToFill.put(stats.getDate(), dailyCount);
        }
        return mapToFill;
    }

    private BigDecimal calculateBalance(List<MessagesStatisticsWithPrice> statsWithPrices){
        return statsWithPrices.stream()
                .map(statsWithPrice -> statsWithPrice.getPrice().multiply(BigDecimal.valueOf(statsWithPrice.getCount())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private long count(List<CountedElementsPerDateWithoutCountryCode> statsWithPrices, ConversationCategory msgType){
        return statsWithPrices.stream()
                .filter(stats -> msgType.equals(stats.getCategory()))
                .mapToLong(CountedElementsPerDateWithoutCountryCode::getCount)
                .sum();
    }

}
