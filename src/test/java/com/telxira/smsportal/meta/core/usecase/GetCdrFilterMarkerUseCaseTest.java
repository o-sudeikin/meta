package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.DestinationFilteringMode;
import com.telxira.smsportal.meta.core.model.DictionaryDialCode;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.require.DictionaryDialCodesRepository;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.core.vo.TenantId;
import com.telxira.smsportal.meta.expose.CdrFilterMarker;
import com.telxira.smsportal.meta.expose.StatusType;
import com.telxira.smsportal.meta.expose.tenancy.MetaAccountStatus;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.Set;
import java.util.UUID;

class GetCdrFilterMarkerUseCaseTest {

   private DictionaryDialCodesRepository dialCodesRepository;
   private MetaAccountRepository accountRepository;

   private GetCdrFilterMarkerUseCase useCase;

   @BeforeEach
   void setUp() {
      dialCodesRepository = Mockito.mock(DictionaryDialCodesRepository.class);
      accountRepository = Mockito.mock(MetaAccountRepository.class);

      useCase = new GetCdrFilterMarkerUseCase(dialCodesRepository, accountRepository);
   }

   @Test
   void generateMarker_shouldGenerateForExistingCustomer() {
      //given
      UUID tenantId = UUID.fromString("12345678-1234-1234-1234-123456789012");

      List<DictionaryDialCode> allCodes = List.of(
              new DictionaryDialCode("1", "United States", "US"),
              new DictionaryDialCode("48", "Poland", "PL"),
              new DictionaryDialCode("49", "Germany", "DE")
      );

      MetaAccount account = new MetaAccount(12L, UUID.fromString("ace01afb-180d-4d6f-bc46-dbc1ca6a7100"), ChannelType.WHATSAPP,
              "Test account", "123123123123", "123123123123123", null, null, null, null, DestinationFilteringMode.DEFAULT,
              false, true, MetaAccountStatus.ACTIVE, null,null);

      Mockito.when(dialCodesRepository.findAll()).thenReturn(allCodes);
      Mockito.when(accountRepository.findAllByTenantExternalId(tenantId)).thenReturn(List.of(account));

      //when
      Mono<CdrFilterMarker> cdrFilterMarkerMono = useCase.generateMarker(TenantId.of(tenantId));

      //then
      StepVerifier.create(cdrFilterMarkerMono)
              .assertNext(cdrFilterMarker -> {
                 Assertions.assertNotNull(cdrFilterMarker);
                 Assertions.assertEquals(1, cdrFilterMarker.accounts().size());
                 Set<StatusType> statusTypes = cdrFilterMarker.lastStatuses();
                 Assertions.assertNotNull(statusTypes);
                 Assertions.assertEquals(8, statusTypes.size());
              })
              .verifyComplete();
      Mockito.verify(dialCodesRepository, Mockito.times(1)).findAll();
      Mockito.verify(accountRepository, Mockito.times(1)).findAllByTenantExternalId(tenantId);
      Mockito.verify(accountRepository, Mockito.never()).findAll();
   }

   @Test
   void generateMarker_shouldGenerateForAdmin() {
      //given

      List<DictionaryDialCode> allCodes = List.of(
              new DictionaryDialCode("1", "United States", "US"),
              new DictionaryDialCode("48", "Poland", "PL"),
              new DictionaryDialCode("49", "Germany", "DE")
      );

      MetaAccount account1 = new MetaAccount(12L, UUID.fromString("ace01afb-180d-4d6f-bc46-dbc1ca6a7100"), ChannelType.WHATSAPP,
              "Test account1", "123123123123", "123123123123123", null, null, null, null, DestinationFilteringMode.DEFAULT,
              false, true, MetaAccountStatus.ACTIVE, null,null);

      MetaAccount account2 = new MetaAccount(13L, UUID.fromString("ace01afb-180d-4d6f-bc46-dbc1ca6a7101"), ChannelType.WHATSAPP,
              "Test account2", "23323232323", "232323232323232", null, null, null, null, DestinationFilteringMode.DEFAULT,
              false, true, MetaAccountStatus.ACTIVE,null,null);

      Mockito.when(dialCodesRepository.findAll()).thenReturn(allCodes);
      Mockito.when(accountRepository.findAll()).thenReturn(List.of(account1, account2));

      //when
      Mono<CdrFilterMarker> cdrFilterMarkerMono = useCase.generateMarker(TenantId.of(null));

      //then
      StepVerifier.create(cdrFilterMarkerMono)
              .assertNext(cdrFilterMarker -> {
                 Assertions.assertNotNull(cdrFilterMarker);
                 Assertions.assertEquals(2, cdrFilterMarker.accounts().size());
                 Set<StatusType> statusTypes = cdrFilterMarker.lastStatuses();
                 Assertions.assertNotNull(statusTypes);
                 Assertions.assertEquals(8, statusTypes.size());
              })
              .verifyComplete();
      Mockito.verify(dialCodesRepository, Mockito.times(1)).findAll();
      Mockito.verify(accountRepository, Mockito.times(1)).findAll();
      Mockito.verify(accountRepository, Mockito.never()).findAllByTenantExternalId(Mockito.any());
   }
}