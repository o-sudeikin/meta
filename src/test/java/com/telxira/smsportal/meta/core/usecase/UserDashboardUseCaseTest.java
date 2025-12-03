package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.require.MetaMessageRepository;
import com.telxira.smsportal.meta.core.vo.ResellerCustomerInfo;
import com.telxira.smsportal.meta.expose.StatisticsCountFilters;
import com.telxira.smsportal.meta.expose.statistics.MonthlyYearCountData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class UserDashboardUseCaseTest {

    @Mock
    private InvoiceUseCase invoiceUseCase;

    @Mock
    private ResellerUseCase resellerUseCase;

    @Mock
    private MetaMessageRepository messageRepository;

    @InjectMocks
    private UserDashboardUseCase userDashboardUseCase;

    @Test
    void testGetMonthlyCountByAppId() {
        String appId = "test-app-id";
        int year = 2023;
        UUID customerId = UUID.randomUUID();

        UUID tenantId1 = UUID.randomUUID();
        UUID tenantId2 = UUID.randomUUID();
        UUID tenantId3 = UUID.randomUUID();
        UUID tenantId4 = UUID.randomUUID();

        List<String> tenants = List.of(tenantId1.toString(), tenantId2.toString(), tenantId3.toString(), tenantId4.toString());
        List<UUID> customers = List.of(tenantId1, tenantId2, tenantId3);

        when(invoiceUseCase.getAllTenantsWithAtLeastOneActiveAccount(any()))
                .thenReturn(Mono.just(tenants));

        when(resellerUseCase.getResellerInfo(any()))
                .thenReturn(new ResellerCustomerInfo(true, customers));

        when(messageRepository.countConversationsPerMonthByTenant(any(), any()))
                .thenReturn(List.of());

        MonthlyYearCountData result = userDashboardUseCase.getMonthlyCountByAppId(appId, year, customerId);

        assertNotNull(result);
        verify(messageRepository, times(3))
                .countConversationsPerMonthByTenant(any(UUID.class), any(StatisticsCountFilters.class));
    }
}
