package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.require.ContactCampaignInfoPullService;
import com.telxira.smsportal.meta.core.require.MetaTargetRepository;
import com.telxira.smsportal.meta.expose.MetaTargetCampaignedHistoryDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

class GetMessageHistoryWithCampaignUseCaseTest {

    private MetaTargetRepository targetRepository;
    private ContactCampaignInfoPullService pullService;

    private GetMessageHistoryWithCampaignUseCase useCase;

    @BeforeEach
    void setUp() {
        targetRepository = Mockito.mock(MetaTargetRepository.class);
        pullService = Mockito.mock(ContactCampaignInfoPullService.class);

        useCase = new GetMessageHistoryWithCampaignUseCase(targetRepository, pullService);
    }

    @Test
    void findTargetsWithCampaignInfoOrderedByLastActivityDesc_shouldReturnPage() {
        //given
        UUID customerUuid = UUID.fromString("9496ab8a-587e-44ea-b7ea-2e654bafe9d7");
        UUID phoneNumberExternalId = UUID.fromString("980d2016-0750-4100-8f7d-f987aafb5a34");
        Pageable pageable = PageRequest.of(0, 10);

        Page<MetaTarget> expectedTargetsPage = provideMetaTargets(phoneNumberExternalId);
        List<ContactCampaignInfo> expectedCampaignInfoList = provideContactCampaignInfo();

        Mockito.when(targetRepository.findAllByAccountExternalIdOrderByLastActivityDesc(eq(phoneNumberExternalId), eq(pageable)))
                .thenReturn(expectedTargetsPage);
        Mockito.when(pullService.retrieveContactCampaignInfo(eq(customerUuid), any()))
                .thenReturn(expectedCampaignInfoList);

        //when
        Mono<Page<MetaTargetCampaignedHistoryDto>> result = useCase.findTargetsWithCampaignInfoOrderedByLastActivityDesc(customerUuid, phoneNumberExternalId, pageable);

        //then
        StepVerifier.create(result)
                .assertNext(page -> {
                    assertNotNull(page);
                    assertEquals(5, page.getContent().size());
                    assertEquals(5, page.getTotalElements());
                    assertEquals(0, page.getNumber());
                    assertEquals(10, page.getSize());

                    // Verify that the first 3 targets have campaign info (matching phone numbers)
                    List<MetaTargetCampaignedHistoryDto> content = page.getContent();
                    int containsCampaignCounter = 0;
                    for (int i = 0; i < 5; i++) {
                        MetaTargetCampaignedHistoryDto dto = content.get(i);
                        if(dto.campaignName() != null && dto.campaignId() != null && dto.foundInContacts()) {
                            containsCampaignCounter++;
                        }
                    }
                    assertEquals(3, containsCampaignCounter);
                })
                .verifyComplete();

        // Verify mock interactions
        Mockito.verify(targetRepository).findAllByAccountExternalIdOrderByLastActivityDesc(phoneNumberExternalId, pageable);
        Mockito.verify(pullService).retrieveContactCampaignInfo(eq(customerUuid), any(Set.class));
    }


    private Page<MetaTarget> provideMetaTargets(UUID phoneNumberExternalId) {
        UUID externalId = UUID.fromString("836851fd-4014-4f2d-b23f-c2d5362a3d1f");
        List<MetaTarget> targets = new ArrayList<>();
        MetaPhoneNumber metaPhoneNumber = provideMetaPhoneNumber(provideMetaAccount(externalId), phoneNumberExternalId);
        for (int i = 0; i < 5; i++) {
            MetaDestination plDestination = providePolandDestination("+4866666666" + i);
            targets.add(MetaTarget.builder()
                    .externalId(UUID.randomUUID())
                    .phoneNumber(metaPhoneNumber)
                    .metaDestination(plDestination)
                    .createdAt(Instant.now())
                    .updatedAt(Instant.now())
                    .lastActivity(Instant.now())
                    .lastMessageReceivedDate(Instant.now())
                    .build());
        }
        return new PageImpl<>(targets);
    }

    private MetaPhoneNumber provideMetaPhoneNumber(MetaAccount account, UUID phoneNumberExternalId) {
        return MetaPhoneNumber.builder()
                .account(account)
                .source("FAKE_SOURCE")
                .externalId(phoneNumberExternalId)
                .phoneNumber("FAKE_PHONE")
                .name("FAKE_NAME")
                .status(PhoneNumberStatus.CONNECTED)
                .isActive(true)
                .build();
    }

    private MetaAccount provideMetaAccount(UUID accountExternalId) {
        return MetaAccount.builder()
                .id(100L)
                .externalId(accountExternalId)
                .channel(ChannelType.WHATSAPP)
                .name("FAKE_ACCOUNT")
                .businessAccountId("FAKE_WABA")
                .accessToken("FAKE_TOKEN")
                .tenant(provideMetaTenant(accountExternalId))
                .metaAppId("meta-app-id")
                .appId("app_id")
                .webhookVerifyToken("token")
                .filteringMode(DestinationFilteringMode.DEFAULT)
                .isDisabled(false)
                .createdAt(Instant.now())
                .build();
    }

    private MetaTenant provideMetaTenant(UUID externalId) {
        return new MetaTenant(10L, externalId, Instant.now(), Instant.now());
    }

    private MetaDestination providePolandDestination(String phoneNumber) {
        MetaDestination destination = new MetaDestination();
        destination.destination(phoneNumber);
        destination.countryCode(48);
        return destination;
    }

    private List<ContactCampaignInfo> provideContactCampaignInfo() {
        List<ContactCampaignInfo> result = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            result.add(new ContactCampaignInfo("Name " + i, "+4866666666" + i, true,
                    (long) i + 1, (long) i + 10, "Campaign #" + i));
        }
        return result;
    }
}