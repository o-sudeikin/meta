package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.message.CountMonthlyStatistics;
import com.telxira.smsportal.meta.core.require.MetaMessageRepository;
import com.telxira.smsportal.meta.core.vo.ResellerCustomerInfo;
import com.telxira.smsportal.meta.expose.StatisticsCountFilters;
import com.telxira.smsportal.meta.expose.invoice.TenantForInvoiceCriteria;
import com.telxira.smsportal.meta.expose.statistics.MonthlyYearCountData;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Component
@Deprecated(forRemoval = true)
public class UserDashboardUseCase {

    private final MetaMessageRepository messageRepository;
    private final InvoiceUseCase invoiceUseCase;
    private final ResellerUseCase resellerUseCase;
    @Value("${meta.app.time-zone:Europe/Zurich}")
    public String appTimeZone;

    public MonthlyYearCountData getMonthlyCount(String tenantId, int year) {
        LocalDate firstDayOfYear = LocalDate.of(year, 1, 1);
        LocalDate lastDayOfYear = LocalDate.of(year, 12, 31);
        StatisticsCountFilters yearCriteria = StatisticsCountFilters.builder().from(firstDayOfYear).to(lastDayOfYear).build();
        List<CountMonthlyStatistics> countMonthlyStatistics = messageRepository.countConversationsPerMonthByTenant(UUID.fromString(tenantId), yearCriteria);
        return MonthlyYearCountData.from(countMonthlyStatistics, year);
    }

    public MonthlyYearCountData getMonthlyCountByAppId(String appId, int year, UUID customerId) {
        LocalDate firstDayOfYear = LocalDate.of(year, 1, 1);
        LocalDate lastDayOfYear = LocalDate.of(year, 12, 31);
        StatisticsCountFilters yearCriteria = StatisticsCountFilters.builder().from(firstDayOfYear).to(lastDayOfYear).build();
        TenantForInvoiceCriteria criteria = TenantForInvoiceCriteria.builder().dateTo(LocalDate.now()).appId(appId).build();
        List<String> tenantsWithActiveAccounts = invoiceUseCase.getAllTenantsWithAtLeastOneActiveAccount(criteria).block();

        ResellerCustomerInfo resellerInfo = resellerUseCase.getResellerInfo(customerId);

        if (resellerInfo.isReseller()) {
            tenantsWithActiveAccounts = tenantsWithActiveAccounts.stream()
                    .map(UUID::fromString)
                    .filter(resellerInfo.customerIds()::contains)
                    .map(UUID::toString)
                    .toList();
        }

        MonthlyYearCountData result = MonthlyYearCountData.builder().year(year).monthlyCount(MonthlyYearCountData.initializeMonthlyCountMap()).build();
        for (String tenantId : tenantsWithActiveAccounts) {
            List<CountMonthlyStatistics> countMonthlyStatistics = messageRepository.countConversationsPerMonthByTenant(UUID.fromString(tenantId), yearCriteria);
            MonthlyYearCountData from = MonthlyYearCountData.from(countMonthlyStatistics, year);
            result = result.substract(from);
        }
        return result;
    }
}
