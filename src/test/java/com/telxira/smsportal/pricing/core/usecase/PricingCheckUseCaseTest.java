package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.require.ActivePricingRepository;
import com.telxira.smsportal.meta.core.require.BannedCountryRepository;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.core.usecase.AcceptMessageUseCase;
import com.telxira.smsportal.meta.core.usecase.PricingCheckUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;
import java.util.UUID;

import static java.util.UUID.randomUUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class PricingCheckUseCaseTest {
    @Mock
    private MetaAccountRepository metaAccountRepository;
    @Mock
    private ActivePricingRepository activePricingRepository;
    @Mock
    private BannedCountryRepository bannedCountryRepository;

    private PricingCheckUseCase pricingCheckUseCase;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        pricingCheckUseCase = new PricingCheckUseCase(metaAccountRepository, activePricingRepository, bannedCountryRepository);
    }

    @Test
    void shouldAcceptMessageIfPricingFound() {
        var tenant = new MetaTenant().setExternalId(randomUUID());
        MetaMessage message = mockMessage(48, tenant.getExternalId());
        var account = new MetaAccount()
                .tenant(tenant)
                .channel(ChannelType.WHATSAPP)
                .businessAccountId(tenant.getExternalId().toString())
                .accessToken("TheAcCeSsToKen")
                .metaAppId("123321")
                .isDisabled(true)
                .externalId(tenant.getExternalId())
                .webhookVerifyToken("the_token")
                .tenant(tenant)
                .appId("appId");
        var phoneNumber = new MetaPhoneNumber()
                .externalId(UUID.fromString("10000000-0000-0000-0000-000000000000"))
                .source("3142592321")
                .account(account)
                .phoneNumber("+48123407819")
                .name("name");

        when(metaAccountRepository.findDefaultForTenant(tenant.getExternalId())).thenReturn(Optional.of(account));
        when(activePricingRepository.isPricingActiveForCountry(48, tenant.getExternalId().toString())).thenReturn(true);

        AcceptMessageUseCase.MessageChecker.CheckResult result = pricingCheckUseCase.canProcessMessage(phoneNumber, message);

        assertFalse(result.rejected());
    }

    @Test
    void shouldAcceptMessageIfPricingNotFound() {
        var tenant = new MetaTenant().setExternalId(randomUUID());
        MetaMessage message = mockMessage(48, tenant.getExternalId());
        var account = new MetaAccount()
                .tenant(tenant)
                .channel(ChannelType.WHATSAPP)
                .businessAccountId(tenant.getExternalId().toString())
                .accessToken("TheAcCeSsToKen")
                .metaAppId("123321")
                .isDisabled(true)
                .externalId(tenant.getExternalId())
                .webhookVerifyToken("the_token")
                .tenant(tenant)
                .appId("appId");
        var phoneNumber = new MetaPhoneNumber()
                .externalId(UUID.fromString("10000000-0000-0000-0000-000000000000"))
                .source("3142592321")
                .account(account)
                .phoneNumber("+48123407819")
                .name("name");

        when(metaAccountRepository.findDefaultForTenant(tenant.getExternalId())).thenReturn(Optional.of(account));
        when(activePricingRepository.isPricingActiveForCountry(48, tenant.getExternalId().toString())).thenReturn(false);

        AcceptMessageUseCase.MessageChecker.CheckResult result = pricingCheckUseCase.canProcessMessage(phoneNumber, message);

        assertTrue(result.rejected());
        assertEquals("No pricing setup or destination country banned for message [123]; message will not be sent", result.reason());
    }

    @Test
    void shouldAcceptMessageIfCountryCanadaOrUsa() {
        var tenant = new MetaTenant().setExternalId(randomUUID());
        MetaMessage message = mockMessage(1, tenant.getExternalId());
        var account = new MetaAccount()
                .tenant(tenant)
                .channel(ChannelType.WHATSAPP)
                .businessAccountId(tenant.getExternalId().toString())
                .accessToken("TheAcCeSsToKen")
                .metaAppId("123321")
                .isDisabled(true)
                .externalId(tenant.getExternalId())
                .webhookVerifyToken("the_token")
                .tenant(tenant)
                .appId("appId");
        var phoneNumberUSA = new MetaPhoneNumber()
                .externalId(UUID.fromString("10000000-0000-0000-0000-000000000000"))
                .source("3142592321")
                .account(account)
                .phoneNumber("+12123407819")
                .name("name");
        var phoneNumberCA = new MetaPhoneNumber()
                .externalId(UUID.fromString("10000000-0000-0000-0000-000000000000"))
                .source("3142592321")
                .account(account)
                .phoneNumber("+14165551234")
                .name("name");

        when(metaAccountRepository.findDefaultForTenant(tenant.getExternalId())).thenReturn(Optional.of(account));
        when(activePricingRepository.isPricingActiveForCountry(1, tenant.getExternalId().toString())).thenReturn(true);

        AcceptMessageUseCase.MessageChecker.CheckResult result = pricingCheckUseCase.canProcessMessage(phoneNumberUSA, message);

        when(metaAccountRepository.findDefaultForTenant(tenant.getExternalId())).thenReturn(Optional.of(account));
        when(activePricingRepository.isPricingActiveForCountry(1, tenant.getExternalId().toString())).thenReturn(true);

        AcceptMessageUseCase.MessageChecker.CheckResult result2 = pricingCheckUseCase.canProcessMessage(phoneNumberCA, message);

        assertFalse(result.rejected());
        assertFalse(result2.rejected());
    }

    @Test
    void shouldNotAcceptMessageIfOtherUSACountry() {
        var tenant = new MetaTenant().setExternalId(randomUUID());
        MetaMessage message = mockMessage(1, tenant.getExternalId());
        var account = new MetaAccount()
                .tenant(tenant)
                .channel(ChannelType.WHATSAPP)
                .businessAccountId(tenant.getExternalId().toString())
                .accessToken("TheAcCeSsToKen")
                .metaAppId("123321")
                .isDisabled(true)
                .externalId(tenant.getExternalId())
                .webhookVerifyToken("the_token")
                .tenant(tenant)
                .appId("appId");
        var phoneNumberNotUSA = new MetaPhoneNumber()
                .externalId(UUID.fromString("10000000-0000-0000-0000-000000000000"))
                .source("3142592321")
                .account(account)
                .phoneNumber("+12423045871")
                .name("name");

        when(metaAccountRepository.findDefaultForTenant(tenant.getExternalId())).thenReturn(Optional.of(account));
        when(activePricingRepository.isPricingActiveForCountry(1, tenant.getExternalId().toString())).thenReturn(true);

        AcceptMessageUseCase.MessageChecker.CheckResult result = pricingCheckUseCase.canProcessMessage(phoneNumberNotUSA, message);

        assertTrue(result.rejected());
    }

    @Test
    void shouldAcceptMessageIfOtherCountry() {
        var tenant = new MetaTenant().setExternalId(randomUUID());
        MetaMessage message = mockMessage(48, tenant.getExternalId());
        var account = new MetaAccount()
                .tenant(tenant)
                .channel(ChannelType.WHATSAPP)
                .businessAccountId(tenant.getExternalId().toString())
                .accessToken("TheAcCeSsToKen")
                .metaAppId("123321")
                .isDisabled(true)
                .externalId(tenant.getExternalId())
                .webhookVerifyToken("the_token")
                .tenant(tenant)
                .appId("appId");
        var phoneNumber = new MetaPhoneNumber()
                .externalId(UUID.fromString("10000000-0000-0000-0000-000000000000"))
                .source("3142592321")
                .account(account)
                .phoneNumber("+48123407819")
                .name("name");

        when(metaAccountRepository.findDefaultForTenant(tenant.getExternalId())).thenReturn(Optional.of(account));
        when(activePricingRepository.isPricingActiveForCountry(48, tenant.getExternalId().toString())).thenReturn(true);

        AcceptMessageUseCase.MessageChecker.CheckResult result = pricingCheckUseCase.canProcessMessage(phoneNumber, message);

        assertFalse(result.rejected());
    }

    @Test
    void shouldThrowWhenMetaAccountNotFound() {
        var tenant = new MetaTenant().setExternalId(randomUUID());
        var message = mockMessage(48, tenant.getExternalId());
        var phoneNumber = mock(MetaPhoneNumber.class);

        when(metaAccountRepository.findDefaultForTenant(tenant.getExternalId())).thenReturn(Optional.empty());

        IllegalStateException exception = assertThrows(IllegalStateException.class, () ->
                pricingCheckUseCase.canProcessMessage(phoneNumber, message));

        assertTrue(exception.getMessage().contains("No default MetaAccount found for tenant: " + tenant.getExternalId()));
    }

    @Test
    void shouldThrowWhenBusinessAccountIdIsNull() {
        var tenant = new MetaTenant().setExternalId(randomUUID());
        var message = mockMessage(48, tenant.getExternalId());
        var account = mock(MetaAccount.class);
        var phoneNumber = mock(MetaPhoneNumber.class);

        when(metaAccountRepository.findDefaultForTenant(tenant.getExternalId())).thenReturn(Optional.of(account));
        when(account.businessAccountId()).thenReturn(null);

        IllegalStateException exception = assertThrows(IllegalStateException.class, () ->
                pricingCheckUseCase.canProcessMessage(phoneNumber, message));

        assertTrue(exception.getMessage().contains("businessAccountId is null for tenant: " + tenant.getExternalId()));
    }

    private MetaMessage mockMessage(int countryCode, UUID tenant) {
        MetaDestination destination = mock(MetaDestination.class);
        when(destination.countryCode()).thenReturn(countryCode);

        MetaTarget target = mock(MetaTarget.class);
        when(target.metaDestination()).thenReturn(destination);

        MetaMessage message = mock(MetaMessage.class);
        when(message.target()).thenReturn(target);
        when(message.tenantExternalId()).thenReturn(tenant);
        when(message.id()).thenReturn(123L);

        return message;
    }

}
