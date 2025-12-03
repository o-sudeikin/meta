package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.vo.ResellerCustomerInfo;
import com.telxira.smsportal.meta.expose.StatisticsCountFilters;
import com.telxira.smsportal.meta.expose.UserBalanceOverviewData;
import com.telxira.smsportal.meta.expose.invoice.TenantForInvoiceCriteria;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Component
public class AdminBalanceOverviewUseCase {

    private final UserBalanceOverviewUseCase userBalanceOverviewUseCase;
    private final InvoiceUseCase invoiceUseCase;
    private final ResellerUseCase resellerUseCase;

    public UserBalanceOverviewData getBalanceOverviewStatistics(String appId, StatisticsCountFilters statisticsCountFilters, UUID customerUuid) {
        TenantForInvoiceCriteria criteria = TenantForInvoiceCriteria.builder().appId(appId).dateTo(statisticsCountFilters.getFrom()).build();
        List<String> tenantsWithActiveAccounts = invoiceUseCase.getAllTenantsWithAtLeastOneActiveAccount(criteria).block();

        ResellerCustomerInfo resellerInfo = resellerUseCase.getResellerInfo(customerUuid);

        if (resellerInfo.isReseller()) {
            tenantsWithActiveAccounts = tenantsWithActiveAccounts.stream()
                    .map(UUID::fromString)
                    .filter(resellerInfo.customerIds()::contains)
                    .map(UUID::toString)
                    .toList();
        }

        UserBalanceOverviewData result = new UserBalanceOverviewData(statisticsCountFilters);
        for (String tenant : tenantsWithActiveAccounts) {
            UserBalanceOverviewData balanceOverviewStatistics = userBalanceOverviewUseCase.getBalanceOverviewStatistics(UUID.fromString(tenant), statisticsCountFilters);
            result = balanceOverviewStatistics.subtract(result);
        }

       return result;
    }
}
