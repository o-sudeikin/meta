package com.telxira.smsportal.pricing.adapter.inbound.rest;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.authorization.BackendTokenGenerator;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaTenant;
import com.telxira.smsportal.meta.outbound.persistence.MetaAccountEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaTenantEntityRepository;
import com.telxira.smsportal.pricing.core.model.*;
import com.telxira.smsportal.pricing.core.port.outbound.BannedCountryRepository;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;

@SpringBootTest
@AutoConfigureWebTestClient
@AutoConfigureTestDatabase(replace = NONE)
@Import({MockedRabbitMqConfig.class})
@DirtiesContext
class PricingControllerTest {

    private static final String BASE_URL = "/api/pricing/{businessAccountId}";

    @Autowired
    private WebTestClient webClient;

    @Autowired
    private PricingRepository pricingRepository;

    @Autowired
    private BannedCountryRepository bannedCountryRepository;

    @Autowired
    private MetaTenantEntityRepository tenantRepository;

    @Autowired
    private MetaAccountEntityRepository accountRepository;

    @BeforeEach
    void cleanPricing() {
        pricingRepository.deleteAll();
        accountRepository.deleteAll();
        tenantRepository.deleteAll();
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
    void shouldReturnEmptyList() {
        // when
        String customerUUID = UUID.randomUUID().toString();
        String businessAccountId = createBusinessAccount("b359c6b7-2df4-48b9-8f1c-906acbdec67d", customerUUID);
        String jwtToken = BackendTokenGenerator
                .createUserTokenWithAppId("userName", "appId", customerUUID);

        var response = webClient.get()
                .uri(BASE_URL, businessAccountId)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange();

        // then
        response.expectStatus().isOk()
                .expectBody().json("""
                        []
                        """); // omitting audit fields
    }

    @Test
    void shouldReturnOnlyOneCustomerData() {
        //given
        String customerUUID = UUID.randomUUID().toString();
        String businessAccountId = createBusinessAccount("b359c6b7-2df4-48b9-8f1c-906acbdec67d", customerUUID);
        String jwtToken = BackendTokenGenerator
                .createUserTokenWithAppId("userName", "appId", customerUUID);

        Pricing customer1 = Pricing.builder()
                .businessAccountId(businessAccountId)
                .schedule(new PricingSchedule(
                        LocalDate.of(2012, 1, 1), LocalDate.of(2012, 12, 31)))
                .country(new Country(34))
                .price(
                        new MessageCategoryDefaultPrice(
                                new BigDecimal("0.1"),
                                new BigDecimal("0.2"),
                                new BigDecimal("0.3"),
                                new BigDecimal("0.4"),
                                new BigDecimal("0.5")))
                .updateReason("update reason 1")
                .build();
        pricingRepository.save(customer1);
        Pricing customer2 = Pricing.builder()
                .businessAccountId(UUID.randomUUID().toString())
                .schedule(new PricingSchedule(
                        LocalDate.of(2012, 1, 1), LocalDate.of(2012, 12, 31)))
                .country(new Country(34))
                .price(
                        new MessageCategoryDefaultPrice(
                                new BigDecimal("0.5"),
                                new BigDecimal("0.6"),
                                new BigDecimal("0.7"),
                                new BigDecimal("0.8"),
                                new BigDecimal("0.9")))
                .updateReason("update reason 2")
                .build();
        pricingRepository.save(customer2);

        // when
        var response = webClient.get()
                .uri(BASE_URL, businessAccountId)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange();

        // then
        response.expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].id").exists()
                .jsonPath("$[0].periodCategory").exists()
                .jsonPath("$[0].country.callingCode").isEqualTo(34)
                .jsonPath("$[0].marketingPrice").isEqualTo(0.1)
                .jsonPath("$[0].utilityPrice").isEqualTo(0.2)
                .jsonPath("$[0].authenticationPrice").isEqualTo(0.3)
                .jsonPath("$[0].authInternationalPrice").isEqualTo(0.4)
                .jsonPath("$[0].servicePrice").isEqualTo(0.5)
                .jsonPath("$[0].startDate").isEqualTo("2012-01-01")
                .jsonPath("$[0].endDate").isEqualTo("2012-12-31")
                .jsonPath("$[0].isBlocked").isEqualTo(false)
                .jsonPath("$[0].updateReason").isEqualTo("update reason 1");
    }

    @Test
    void shouldReturnCustomerDataWithMarkedBlockedCountries() {
        //given
        String customerUUID = UUID.randomUUID().toString();
        String businessAccountId = createBusinessAccount("b359c6b7-2df4-48b9-8f1c-906acbdec67d", customerUUID);
        String jwtToken = BackendTokenGenerator
                .createUserTokenWithAppId("userName", "appId", customerUUID);

        BannedCountry bannedCountry = BannedCountry.builder()
                .country(new Country(48))
                .businessAccountId(businessAccountId)
                .build();
        bannedCountryRepository.save(bannedCountry);

        Pricing countryPrice1 = Pricing.builder()
                .businessAccountId(businessAccountId)
                .schedule(new PricingSchedule(
                        LocalDate.of(2012, 1, 1), LocalDate.of(2012, 12, 31)))
                .country(new Country(34))
                .price(
                        new MessageCategoryDefaultPrice(
                                new BigDecimal("0.1"),
                                new BigDecimal("0.2"),
                                new BigDecimal("0.3"),
                                new BigDecimal("0.4"),
                                new BigDecimal("0.5")))
                .build();
        pricingRepository.save(countryPrice1);
        Pricing countryPrice2 = Pricing.builder()
                .businessAccountId(businessAccountId)
                .schedule(new PricingSchedule(
                        LocalDate.of(2012, 1, 1), LocalDate.of(2012, 12, 31)))
                .country(new Country(48))
                .price(
                        new MessageCategoryDefaultPrice(
                                new BigDecimal("0.5"),
                                new BigDecimal("0.6"),
                                new BigDecimal("0.7"),
                                new BigDecimal("0.8"),
                                new BigDecimal("0.9")))
                .build();
        pricingRepository.save(countryPrice2);

        // when
        var response = webClient.get()
                .uri(BASE_URL, businessAccountId)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange();

        // then
        response.expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].id").exists()
                .jsonPath("$[0].periodCategory").exists()
                .jsonPath("$[0].country.callingCode").isEqualTo(34)
                .jsonPath("$[0].marketingPrice").isEqualTo(0.1)
                .jsonPath("$[0].utilityPrice").isEqualTo(0.2)
                .jsonPath("$[0].authenticationPrice").isEqualTo(0.3)
                .jsonPath("$[0].authInternationalPrice").isEqualTo(0.4)
                .jsonPath("$[0].servicePrice").isEqualTo(0.5)
                .jsonPath("$[0].startDate").isEqualTo("2012-01-01")
                .jsonPath("$[0].endDate").isEqualTo("2012-12-31")
                .jsonPath("$[0].isBlocked").isEqualTo(false)
                .jsonPath("$[1].id").exists()
                .jsonPath("$[1].periodCategory").exists()
                .jsonPath("$[1].country.callingCode").isEqualTo(48)
                .jsonPath("$[1].marketingPrice").isEqualTo(0.5)
                .jsonPath("$[1].utilityPrice").isEqualTo(0.6)
                .jsonPath("$[1].authenticationPrice").isEqualTo(0.7)
                .jsonPath("$[1].authInternationalPrice").isEqualTo(0.8)
                .jsonPath("$[1].servicePrice").isEqualTo(0.9)
                .jsonPath("$[1].startDate").isEqualTo("2012-01-01")
                .jsonPath("$[1].endDate").isEqualTo("2012-12-31")
                .jsonPath("$[1].isBlocked").isEqualTo(true);

    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteFuturePricing() {
        String businessAccId = UUID.randomUUID().toString();
        String businessAccountId = createBusinessAccount(businessAccId, businessAccId);

        Pricing pricingFuture = Pricing.builder()
                .businessAccountId(businessAccId)
                .schedule(new PricingSchedule(
                        LocalDate.now().plusDays(1), LocalDate.now().plusDays(2)))
                .country(new Country(48))
                .price(
                        new MessageCategoryDefaultPrice(
                                new BigDecimal("0.1"),
                                new BigDecimal("0.2"),
                                new BigDecimal("0.3"),
                                new BigDecimal("0.4"),
                                new BigDecimal("0.5")))
                .updateReason("update reason 1")
                .build();
        Pricing save = pricingRepository.save(pricingFuture);

        var response = webClient.delete()
                .uri(BASE_URL + "/price/{id}", businessAccountId, save.getId())
                .exchange();
        response.expectStatus().isOk();
    }

    @Test
    void shouldReturnPricingWithDialCodeDuplicate() {
        //given
        String customerUUID = UUID.randomUUID().toString();
        String businessAccountId = createBusinessAccount("b359c6b7-2df4-48b9-8f1c-906acbdec67d", customerUUID);
        String jwtToken = BackendTokenGenerator
                .createUserTokenWithAppId("userName", "appId", customerUUID);

        Pricing customer1 = Pricing.builder()
                .businessAccountId(businessAccountId)
                .schedule(new PricingSchedule(
                        LocalDate.of(2012, 1, 1), LocalDate.of(2012, 12, 31)))
                .country(new Country(1))
                .price(
                        new MessageCategoryDefaultPrice(
                                new BigDecimal("0.1"),
                                new BigDecimal("0.2"),
                                new BigDecimal("0.3"),
                                new BigDecimal("0.4"),
                                new BigDecimal("0.5")))
                .updateReason("update reason 1")
                .build();
        pricingRepository.save(customer1);

        // when
        var response = webClient.get()
                .uri(BASE_URL, businessAccountId)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange();

        // then
        response.expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].id").exists()
                .jsonPath("$[0].periodCategory").exists()
                .jsonPath("$[0].country.callingCode").isEqualTo(1)
                .jsonPath("$[0].countryName").isEqualTo("Canada/USA")
                .jsonPath("$[0].marketingPrice").isEqualTo(0.1)
                .jsonPath("$[0].utilityPrice").isEqualTo(0.2)
                .jsonPath("$[0].authenticationPrice").isEqualTo(0.3)
                .jsonPath("$[0].authInternationalPrice").isEqualTo(0.4)
                .jsonPath("$[0].servicePrice").isEqualTo(0.5)
                .jsonPath("$[0].startDate").isEqualTo("2012-01-01")
                .jsonPath("$[0].endDate").isEqualTo("2012-12-31")
                .jsonPath("$[0].isBlocked").isEqualTo(false)
                .jsonPath("$[0].updateReason").isEqualTo("update reason 1");

    }

    @Test
    void shouldReturnPricingWithDialCodeSingle() {
        //given
        String customerUUID = UUID.randomUUID().toString();
        String businessAccountId = createBusinessAccount("b359c6b7-2df4-48b9-8f1c-906acbdec67d", customerUUID);
        String jwtToken = BackendTokenGenerator
                .createUserTokenWithAppId("userName", "appId", customerUUID);

        Pricing customer1 = Pricing.builder()
                .businessAccountId(businessAccountId)
                .schedule(new PricingSchedule(
                        LocalDate.of(2012, 1, 1), LocalDate.of(2012, 12, 31)))
                .country(new Country(33))
                .price(
                        new MessageCategoryDefaultPrice(
                                new BigDecimal("0.1"),
                                new BigDecimal("0.2"),
                                new BigDecimal("0.3"),
                                new BigDecimal("0.4"),
                                new BigDecimal("0.5")))
                .updateReason("update reason 1")
                .build();
        pricingRepository.save(customer1);

        // when
        var response = webClient.get()
                .uri(BASE_URL, businessAccountId)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange();

        // then
        response.expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].id").exists()
                .jsonPath("$[0].periodCategory").exists()
                .jsonPath("$[0].country.callingCode").isEqualTo(33)
                .jsonPath("$[0].countryName").isEqualTo("France")
                .jsonPath("$[0].marketingPrice").isEqualTo(0.1)
                .jsonPath("$[0].utilityPrice").isEqualTo(0.2)
                .jsonPath("$[0].authenticationPrice").isEqualTo(0.3)
                .jsonPath("$[0].authInternationalPrice").isEqualTo(0.4)
                .jsonPath("$[0].servicePrice").isEqualTo(0.5)
                .jsonPath("$[0].startDate").isEqualTo("2012-01-01")
                .jsonPath("$[0].endDate").isEqualTo("2012-12-31")
                .jsonPath("$[0].isBlocked").isEqualTo(false)
                .jsonPath("$[0].updateReason").isEqualTo("update reason 1");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deletePastPricing() {
        String businessAccId = UUID.randomUUID().toString();
        String businessAccountId = createBusinessAccount(businessAccId, businessAccId);

        Pricing pricingFuture = Pricing.builder()
                .businessAccountId(businessAccId)
                .schedule(new PricingSchedule(
                        LocalDate.now().minusDays(2), LocalDate.now().minusDays(1)))
                .country(new Country(48))
                .price(
                        new MessageCategoryDefaultPrice(
                                new BigDecimal("0.1"),
                                new BigDecimal("0.2"),
                                new BigDecimal("0.3"),
                                new BigDecimal("0.4"),
                                new BigDecimal("0.5")))
                .updateReason("update reason 1")
                .build();
        Pricing save = pricingRepository.save(pricingFuture);

        var response = webClient.delete()
                .uri(BASE_URL + "/price/{id}", businessAccountId, save.getId())
                .exchange();
        response.expectStatus().isOk();
    }

    @Test
    void shouldHaveAccessIfBusinessAccountIdMatchLoggedUserCustomerUUID() {
        //given
        String customerUUID = UUID.randomUUID().toString();
        String businessAccountId = createBusinessAccount("b359c6b7-2df4-48b9-8f1c-906acbdec671", customerUUID);
        String jwtToken = BackendTokenGenerator.createUserTokenWithAppId(
                "userName", "appId", customerUUID);

        webClient.get()
                .uri(BASE_URL, businessAccountId)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange().expectStatus().isOk();
    }

    @Test
    void shouldNotHaveAccess_LoggedUserCustomerUUIDNotMatchTenantIdForBusinessAccountId() {
        //given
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
    void shouldRetrievePricingForAdmin() {
        //given
        String customerUUID = UUID.randomUUID().toString();
        String businessAccountId = createBusinessAccount("b359c6b7-2df4-48b9-8f1c-906acbdec672", customerUUID);
        String jwtToken = BackendTokenGenerator.createAdminTokenWithAppId("userName", "appId");

        webClient.get()
                .uri(BASE_URL, businessAccountId)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange().expectStatus().isOk();
    }

}