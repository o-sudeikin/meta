package com.telxira.smsportal.pricing.adapter.inbound.rest;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.authorization.BackendTokenGenerator;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaTenant;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaTenantEntityRepository;
import com.telxira.smsportal.pricing.adapter.outbound.BannedCountryJpaRepositoryAdapter;
import com.telxira.smsportal.pricing.core.model.*;
import com.telxira.smsportal.pricing.core.usecase.BanPricingForCountryUseCase;
import com.telxira.smsportal.pricing.core.usecase.RetrieveAllCountriesBannedFromPricingUseCase;
import com.telxira.smsportal.pricing.core.usecase.UnbanPricingForCountryUseCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.reactive.server.WebTestClient;

import javax.security.auth.login.AccountNotFoundException;
import java.util.List;
import java.util.UUID;

import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;

@SpringBootTest
@AutoConfigureWebTestClient
@AutoConfigureTestDatabase(replace = NONE)
@Import({MockedRabbitMqConfig.class})
@DirtiesContext
class BannedCountryControllerTest {

    private static final String BASE_URL = "/api/pricing/{businessAccountId}/country/banned";

    @Autowired
    private WebTestClient webClient;

    @Autowired
    private BannedCountryJpaRepositoryAdapter bannedCountryRepository;

    @MockBean
    private BanPricingForCountryUseCase banPricingForCountryUseCase;

    @MockBean
    private RetrieveAllCountriesBannedFromPricingUseCase retrieveAllCountriesBannedFromPricingUseCase;

    @MockBean
    private UnbanPricingForCountryUseCase unbanPricingForCountryUseCase;

    @Autowired
    private MetaTenantEntityRepository tenantRepository;

    @Autowired
    private MetaAccountRepository metaAccountRepository;

    @AfterEach
    void teardown() {
        bannedCountryRepository.deleteAll();
    }

    @Test
    void shouldBanPricingForCountry() throws AccountNotFoundException {
        // given
        String customerUUID = UUID.randomUUID().toString();
        String businessAccountId = createBusinessAccount(customerUUID);
        String jwtToken = BackendTokenGenerator
                .createAdminTokenWithAppId("userName", "appId");

        var callingCode = 34;

        // when
        var response = webClient.post()
                .uri(BASE_URL + "/{callingCode}", businessAccountId, callingCode)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange();

        // then
        response.expectStatus().isOk();

        // and
        verify(banPricingForCountryUseCase)
                .banPricingForCountry(new BanPricingForCountryCommand(new Country(callingCode), businessAccountId));
    }

    @Test
    void shouldForbiddenBanPricingForCountry() {
        String customerUUID = UUID.randomUUID().toString();
        String businessAccountId = createBusinessAccount("b359c6b7-2df4-48b9-8f1c-906acbdec671");
        String jwtToken = BackendTokenGenerator
                .createUserTokenWithAppId("userName", "appId", customerUUID);

        var callingCode = 34;
        var response = webClient.post()
                .uri(BASE_URL + "/{callingCode}", businessAccountId, callingCode)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange();
        response.expectStatus().isForbidden();
    }

    @Test
    void shouldAdminAllowBanPricingForCountry() {
        String customerUUID = UUID.randomUUID().toString();
        String businessAccountId = createBusinessAccount(customerUUID);
        String jwtToken = BackendTokenGenerator
                .createAdminTokenWithAppId("userName", "appId");

        var callingCode = 34;
        var response = webClient.post()
                .uri(BASE_URL + "/{callingCode}", businessAccountId, callingCode)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange();
        response.expectStatus().isOk();
    }

    @Test
    void shouldAdminAllowRetrieveAllBannedCountries() {
        String customerUUID = UUID.randomUUID().toString();
        String businessAccountId = createBusinessAccount(customerUUID);
        String jwtToken = BackendTokenGenerator
                .createAdminTokenWithAppId("userName", "appId");

        // and
        var query = new RetrieveAllBannedCountriesQuery(businessAccountId);
        when(retrieveAllCountriesBannedFromPricingUseCase.retrieveAllCountriesBannedFromPricing(query))
                .thenReturn(List.of(
                        BannedCountry.builder()
                                .id(123L)
                                .country(new Country(34))
                                .businessAccountId(businessAccountId)
                                .build()));

        // when
        var response = webClient.get()
                .uri(BASE_URL, businessAccountId)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange();

        // then
        response.expectStatus().isOk()
                .expectBody().json("""
                        [
                          {
                            "id": 123,
                            "country": {
                              "callingCode": 34
                            },
                            "businessAccountId": "%s"
                          }
                        ]
                        """.formatted(businessAccountId));
    }

    @Test
    void shouldForbiddenRetrieveAllBannedCountries() {
        String customerUUID = UUID.randomUUID().toString();
        String businessAccountId = createBusinessAccount(customerUUID);
        String jwtToken = BackendTokenGenerator
                .createUserTokenWithAppId("userName", "appId", customerUUID);

        var query = new RetrieveAllBannedCountriesQuery(businessAccountId);
        when(retrieveAllCountriesBannedFromPricingUseCase.retrieveAllCountriesBannedFromPricing(query))
                .thenReturn(List.of(
                        BannedCountry.builder()
                                .id(123L)
                                .country(new Country(34))
                                .businessAccountId(businessAccountId)
                                .build()));

        var response = webClient.get()
                .uri(BASE_URL, businessAccountId)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange();
        response.expectStatus().isForbidden();
    }

    @Test
    void shouldUnbanPricingForCountry() {
        // given
        String customerUUID = UUID.randomUUID().toString();
        String businessAccountId = createBusinessAccount(customerUUID);
        String jwtToken = BackendTokenGenerator
                .createAdminTokenWithAppId("userName", "appId");

        var callingCode = 34;

        // when
        var response = webClient.delete()
                .uri(BASE_URL + "/{callingCode}", businessAccountId, callingCode)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange();

        // then
        response.expectStatus().isOk();

        // and
        verify(unbanPricingForCountryUseCase)
                .unbanPricingForCountry(new UnbanPricingForCountryCommand(new Country(callingCode), businessAccountId));
    }

    @Test
    void shouldForbiddenUnbanPricingForCountry() {
        String customerUUID = UUID.randomUUID().toString();
        String businessAccountId = createBusinessAccount("b359c6b7-2df4-48b9-8f1c-906acbdec673");
        String jwtToken = BackendTokenGenerator
                .createUserTokenWithAppId("userName", "appId", customerUUID);

        var callingCode = 34;
        var response = webClient.delete()
                .uri(BASE_URL + "/{callingCode}", businessAccountId, callingCode)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange();
        response.expectStatus().isForbidden();
    }

    @Test
    void shouldAdminAllowUnbanPricingForCountry() {
        String customerUUID = UUID.randomUUID().toString();
        String businessAccountId = createBusinessAccount(customerUUID);
        String jwtToken = BackendTokenGenerator
                .createAdminTokenWithAppId("userName", "appId");

        var callingCode = 34;
        var response = webClient.delete()
                .uri(BASE_URL + "/{callingCode}", businessAccountId, callingCode)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange();
        response.expectStatus().isOk();
    }

    private String createBusinessAccount(String businessAccountId) {
        MetaTenant tenant = tenantRepository.save(new MetaTenant().setExternalId(UUID.fromString(businessAccountId)));
        MetaAccount account = metaAccountRepository.save(new MetaAccount()
                .tenant(tenant)
                .channel(WHATSAPP)
                .businessAccountId(businessAccountId)
                .accessToken("TheAcCeSsToKen")
                .externalId(UUID.fromString(businessAccountId))
                .metaAppId("123321")
                .webhookVerifyToken("the_token")
                .appId("appId"));
        return account.businessAccountId();
    }
}