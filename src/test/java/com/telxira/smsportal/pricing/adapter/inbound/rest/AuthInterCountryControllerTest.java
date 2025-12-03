package com.telxira.smsportal.pricing.adapter.inbound.rest;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.authorization.BackendTokenGenerator;
import com.telxira.smsportal.meta.core.model.AuthInterCountry;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaTenant;
import com.telxira.smsportal.meta.outbound.persistence.MetaAccountEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaTenantEntityRepository;
import com.telxira.smsportal.pricing.core.usecase.AuthInterCountryUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;

@SpringBootTest
@AutoConfigureWebTestClient
@AutoConfigureTestDatabase(replace = NONE)
@Import({MockedRabbitMqConfig.class})
@DirtiesContext
class AuthInterCountryControllerTest {

    private static final String BASE_URL = "/api/auth-international-country/{businessAccountId}";

    @Autowired
    private WebTestClient webClient;

    @Autowired
    private MetaTenantEntityRepository tenantRepository;

    @Autowired
    private MetaAccountEntityRepository accountRepository;

    @Mock
    private AuthInterCountryUseCase authInterCountryUseCase;

    @BeforeEach
    void cleanup() {
        accountRepository.deleteAll();
        tenantRepository.deleteAll();
        when(authInterCountryUseCase.findAll()).thenReturn(Mono.just(List.of()));
    }

    private String createBusinessAccount(String businessAccountId, String customerUUID) {
        MetaTenant tenant = tenantRepository.save(new MetaTenant().setExternalId(UUID.fromString(customerUUID)));
        MetaAccount account = accountRepository.save(new MetaAccount()
                .tenant(tenant)
                .channel(WHATSAPP)
                .businessAccountId(businessAccountId)
                .accessToken("TheAcCeSsToKen")
                .externalId(UUID.randomUUID())
                .metaAppId("123321")
                .webhookVerifyToken("the_token")
                .appId("appId"));
        return account.businessAccountId();
    }

    @Test
    void shouldReturnCountryData() {
        String customerUUID = UUID.randomUUID().toString();
        String businessAccountId = createBusinessAccount("b359c6b7-2df4-48b9-8f1c-906acbdec67d", customerUUID);
        String jwtToken = BackendTokenGenerator
                .createAdminTokenWithAppId("userName", customerUUID);

        AuthInterCountry authCountry = new AuthInterCountry();
        authCountry.setCallingCode(48);
        authCountry.setCountryName("Poland");
        when(authInterCountryUseCase.findAll()).thenReturn(Mono.just(List.of(authCountry)));

        var response = webClient.get()
                .uri(BASE_URL, businessAccountId)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange();

        response.expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].callingCode").isEqualTo(20)
                .jsonPath("$[0].countryName").isEqualTo("Egypt")
                .jsonPath("$[0].rateEligibility").isEqualTo(false);
    }

    @Test
    void shouldFindByCallingCode() {
        String customerUUID = UUID.randomUUID().toString();
        String businessAccountId = createBusinessAccount("b359c6b7-2df4-48b9-8f1c-906acbdec67d", customerUUID);
        String jwtToken = BackendTokenGenerator
                .createAdminTokenWithAppId("userName", "appId");

        AuthInterCountry authCountry = new AuthInterCountry();
        authCountry.setCallingCode(20);
        authCountry.setCountryName("Egypt");
        when(authInterCountryUseCase.findByCallingCodeAuthInterCountries(20)).thenReturn(Mono.just(authCountry));

        var response = webClient.get()
                .uri(BASE_URL + "/{callingCode}", businessAccountId, 20)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange();

        response.expectStatus().isOk()
                .expectBody()
                .jsonPath("$.callingCode").isEqualTo(20)
                .jsonPath("$.countryName").isEqualTo("Egypt")
                .jsonPath("$.rateEligibility").isEqualTo(false);
    }

    @Test
    void shouldSaveAuthInterCountry() {
        String businessAccId = UUID.randomUUID().toString();
        String businessAccountId = createBusinessAccount(businessAccId, businessAccId);
        String jwtToken = BackendTokenGenerator
                .createAdminTokenWithAppId("userName", "appId");

        AuthInterCountry authCountry = new AuthInterCountry();
        authCountry.setCallingCode(48);
        authCountry.setCountryName("Turkey");
        when(authInterCountryUseCase.save(any(AuthInterCountry.class))).thenReturn(Mono.just(authCountry));

        var response = webClient.post()
                .uri(BASE_URL, businessAccountId)
                .header("Authorization", "Bearer " + jwtToken)
                .bodyValue(authCountry)
                .exchange();

        response.expectStatus().isOk()
                .expectBody()
                .jsonPath("$.callingCode").isEqualTo(48)
                .jsonPath("$.countryName").isEqualTo("Poland")
                .jsonPath("$.rateEligibility").isEqualTo(false);
    }

    @Test
    void shouldNotHaveAccessLoggedUserCustomerUUIDNotMatchTenantIdForBusinessAccountId() {
        String customerUUID = UUID.randomUUID().toString();
        String businessAccountId = createBusinessAccount("b359c6b7-2df4-48b9-8f1c-906acbdec672", customerUUID);
        String jwtToken = BackendTokenGenerator.createUserTokenWithAppId(
                "userName", "appId", UUID.randomUUID().toString());

        webClient.get()
                .uri(BASE_URL, businessAccountId)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange().expectStatus().isForbidden();
    }

    @Test
    void shouldRetrieveDataForAdmin() {
        String customerUUID = UUID.randomUUID().toString();
        String businessAccountId = createBusinessAccount("b359c6b7-2df4-48b9-8f1c-906acbdec672", customerUUID);
        String jwtToken = BackendTokenGenerator.createAdminTokenWithAppId("userName", "appId");

        webClient.get()
                .uri(BASE_URL, businessAccountId)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange().expectStatus().isOk();
    }
}

