package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.vo.ResellerCustomerInfo;
import com.telxira.smsportal.meta.expose.StatisticsCountFilters;
import com.telxira.smsportal.meta.expose.UserBalanceOverviewData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import reactor.core.publisher.Mono;

@ExtendWith(MockitoExtension.class)
public class AdminBalanceOverviewUseCaseTest {

    @Mock
    private UserBalanceOverviewUseCase userBalanceOverviewUseCase;

    @Mock
    private InvoiceUseCase invoiceUseCase;

    @Mock
    private ResellerUseCase resellerUseCase;

    @InjectMocks
    private AdminBalanceOverviewUseCase balanceOverviewUseCase;

    @Test
    public void testGetBalanceOverviewStatistics() {
        StatisticsCountFilters filters = StatisticsCountFilters.builder()
                .from(LocalDate.now().minusDays(1))
                .to(LocalDate.now().plusDays(1))
                .build();

        UUID tenantId1 = UUID.randomUUID();
        UUID tenantId2 = UUID.randomUUID();
        UUID tenantId3 = UUID.randomUUID();
        UUID tenantId4 = UUID.randomUUID();

        UUID customerId = UUID.randomUUID();

        List<String> tenants = List.of(tenantId1.toString(), tenantId2.toString(), tenantId3.toString(), tenantId4.toString());
        List<UUID> customers = List.of(tenantId1, tenantId2, tenantId3);

        when(invoiceUseCase.getAllTenantsWithAtLeastOneActiveAccount(any()))
                .thenReturn(Mono.just(tenants));
        when(resellerUseCase.getResellerInfo(any()))
                .thenReturn(new ResellerCustomerInfo(true, customers));
        when(userBalanceOverviewUseCase.getBalanceOverviewStatistics(any(), any()))
                .thenReturn(new UserBalanceOverviewData(filters));


        UserBalanceOverviewData result = balanceOverviewUseCase.getBalanceOverviewStatistics("appId", filters, customerId);


        assertNotNull(result);
        verify(userBalanceOverviewUseCase, times(3))
                .getBalanceOverviewStatistics(any(UUID.class), eq(filters));
    }
}