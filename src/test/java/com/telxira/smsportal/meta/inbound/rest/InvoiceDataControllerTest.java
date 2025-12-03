package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.MetaMessageStatus;
import com.telxira.smsportal.meta.core.model.message.WhatsAppMessageConversation;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTextMessage;
import com.telxira.smsportal.meta.expose.ConversationCategory;
import com.telxira.smsportal.meta.expose.StatusType;
import com.telxira.smsportal.meta.outbound.persistence.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.auditing.AuditingHandler;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.UUID;

import static java.time.ZoneOffset.UTC;
import static java.util.UUID.randomUUID;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;

@DirtiesContext
@SpringBootTest
@AutoConfigureWebTestClient
@AutoConfigureTestDatabase(replace = NONE)
@Import(MockedRabbitMqConfig.class)
class InvoiceDataControllerTest {

    @Autowired
    private WebTestClient webClient;

    @MockBean
    private DateTimeProvider dateTimeProvider;

    @Autowired
    private MetaTenantEntityRepository tenantRepository;

    @Autowired
    private MetaAccountEntityRepository accountRepository;

    @Autowired
    private MetaTargetEntityRepository targetRepository;

    @Autowired
    private PriceListEntityRepository priceListRepository;

    @Autowired
    private MetaMessageEntityRepository messageRepository;

    @Autowired
    private MetaMessageStatusEntityRepository statusRepository;

    @Autowired
    private MetaPhoneNumberEntityRepository metaPhoneNumberEntityRepository;

    @Autowired
    private WhatsappPriceListMonthlyFeeEntityRepository whatsappPriceListMonthlyFeeEntityRepository;

    @SpyBean
    private AuditingHandler handler;

    @BeforeEach
    void setUp() {
        handler.setDateTimeProvider(dateTimeProvider);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturnOnlyMonthlyFeeWithZerosInvoiceDetailsForTenant() {
        // given
        when(dateTimeProvider.getNow()).thenReturn(Optional.of(LocalDate.of(2001,1,1)));
        var tenant = tenantRepository.save(
                new MetaTenant()
                        .setExternalId(UUID.fromString("323e4567-e89b-12d3-a456-426614174010"))
        );
        accountRepository.save(MetaAccount.builder()
                .filteringMode(DestinationFilteringMode.DEFAULT)
                        .metaAppId("test1")
                        .accessToken("test1")
                        .businessAccountId("test1")
                        .externalId(UUID.randomUUID())
                        .webhookVerifyToken("test1")
                        .channel(ChannelType.WHATSAPP)
                .tenant(tenant)
                .appId("sms-portal")
                .build());
        preparePriceList(tenant);
        // when
        webClient
                .get()
                .uri("/api/invoice/{tenantId}?appId={appId}&from={from}&to={to}",
                        tenant.getExternalId(),
                        "sms-portal",
                        "2023-05-01",
                        "2023-05-31")
                .exchange()
                // then
                .expectStatus().isOk()
                .expectBody().json("""
                        {
                            "whatsappMonthlyFee":1.0000,
                            "whatsappConversationSum":0,
                            "whatsappConversationFee":0,
                            "whatsappInvoiceDetailsForExcelDTOList":
                                []
                            }
                        """, true);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturnInvoiceDetailsForTenant() {
        // given
        when(dateTimeProvider.getNow()).thenReturn(Optional.of(LocalDate.of(2001,1,1)));
        var tenant = tenantRepository.save(
                new MetaTenant()
                        .setExternalId(UUID.fromString("123e4567-e89b-12d3-a456-426614174000"))
        );
        var account = accountRepository.save(MetaAccount.builder()
                .filteringMode(DestinationFilteringMode.DEFAULT)
                .metaAppId("test")
                .accessToken("test")
                .businessAccountId("test")
                .externalId(UUID.randomUUID())
                .webhookVerifyToken("test")
                .channel(ChannelType.WHATSAPP)
                .tenant(tenant)
                .appId("sms-portal")
                .build());
        var phoneNumber = metaPhoneNumberEntityRepository.save(MetaPhoneNumber.builder()
                        .externalId(UUID.randomUUID())
                        .source("test")
                        .account(account)
                        .phoneNumber("fake")
                        .name("name")
                .build());
        prepareTestData(phoneNumber);
        preparePriceList(tenant);
        // when
        webClient
                .get()
                .uri("/api/invoice/{tenantId}?appId={appId}&from={from}&to={to}",
                        tenant.getExternalId(),
                        "sms-portal",
                        "2023-05-01",
                        "2023-05-31")
                .exchange()
                // then
                .expectStatus().isOk()
                .expectBody().json("""
                        {
                            "whatsappMonthlyFee":4006.00,
                            "whatsappConversationSum":3,
                            "whatsappInvoiceDetailsForExcelDTOList":
                                [{"msgType":"SERVICE","destination":"Italy","rate":3.0000,"msgCount":1,"income":3.0000},{"msgType":"SERVICE","destination":"Poland","rate":3.0000,"msgCount":1,"income":3.0000},{"msgType":"SERVICE","destination":"default","rate":4000.0000,"msgCount":1,"income":4000.0000}]
                            }
                        """, true);
    }

    private void preparePriceList(MetaTenant tenant) {
        MetaPriceList metaPriceList = new MetaPriceList();
        metaPriceList.setTenant(tenant);
        metaPriceList.setCountryCode(48);
        metaPriceList.setAuthenticationPrice(BigDecimal.TEN);
        metaPriceList.setUtilityPrice(BigDecimal.ONE);
        metaPriceList.setMarketingPrice(BigDecimal.valueOf(2L));
        metaPriceList.setServicePrice(BigDecimal.valueOf(3L));
        priceListRepository.save(metaPriceList);

        MetaPriceList metaPriceList2 = new MetaPriceList();
        metaPriceList2.setTenant(tenant);
        metaPriceList2.setCountryCode(39);
        metaPriceList2.setAuthenticationPrice(BigDecimal.TEN);
        metaPriceList2.setUtilityPrice(BigDecimal.ONE);
        metaPriceList2.setMarketingPrice(BigDecimal.valueOf(2L));
        metaPriceList2.setServicePrice(BigDecimal.valueOf(3L));
        priceListRepository.save(metaPriceList2);

        WhatsappPriceListMonthlyFee fees = new WhatsappPriceListMonthlyFee();
        fees.setTenant(tenant);
        fees.setFee(BigDecimal.ONE);
        fees.setDefaultUtilityPrice(BigDecimal.valueOf(1000L));
        fees.setDefaultAuthenticationPrice(BigDecimal.valueOf(2000L));
        fees.setDefaultMarketingPrice(BigDecimal.valueOf(3000L));
        fees.setDefaultServicePrice(BigDecimal.valueOf(4000L));
        whatsappPriceListMonthlyFeeEntityRepository.save(fees);
    }

    private void prepareTestData(MetaPhoneNumber phoneNumber) {
        //3 transactional   48 - 3*1  =  3
        //4 promotional     31 - 4*20 = 80
        //5 promotional     48 - 5*10 = 50
        //---------------------------- 133

        prepareMessageData(phoneNumber, 48, null, "1",
                LocalDateTime.of(2023, 5, 12, 10, 13, 14).atZone(UTC));
        prepareMessageData(phoneNumber, 48, null, "2",
                LocalDateTime.of(2023, 5, 12, 10, 13, 14).atZone(UTC));
        prepareMessageData(phoneNumber, 48, null, "3",
                LocalDateTime.of(2023, 5, 12, 11, 13, 14).atZone(UTC));
        prepareMessageData(phoneNumber, 39, null, "4",
                LocalDateTime.of(2023, 5, 13, 12, 13, 14).atZone(UTC));
        prepareMessageData(phoneNumber, 48, "123", "5",
                LocalDateTime.of(2023, 5, 13, 12, 13, 14).atZone(UTC));
        prepareMessageData(phoneNumber, 39, null, "6",
                LocalDateTime.of(2023, 5, 13, 10, 13, 14).atZone(UTC));
        prepareMessageData(phoneNumber, 39, null, "7",
                LocalDateTime.of(2023, 5, 13, 11, 13, 14).atZone(UTC));
        prepareMessageData(phoneNumber, 39, null, "8",
                LocalDateTime.of(2023, 5, 13, 11, 13, 14).atZone(UTC));
        prepareMessageData(phoneNumber, 48, "123", "9",
                LocalDateTime.of(2023, 5, 21, 12, 13, 14).atZone(UTC));
        prepareMessageData(phoneNumber, 48, "123", "10",
                LocalDateTime.of(2023, 5, 22, 13, 13, 14).atZone(UTC));
        prepareMessageData(phoneNumber, 48, null, "11",
                LocalDateTime.of(2023, 5, 24, 14, 13, 14).atZone(UTC));
        prepareMessageData(phoneNumber, 48, null, "12",
                LocalDateTime.of(2023, 5, 31, 14, 13, 14).atZone(UTC));
        //666 is not in pricelist -> default price
        prepareMessageData(phoneNumber, 666, null, "13",
                LocalDateTime.of(2023, 5, 20, 14, 13, 14).atZone(UTC));

    }

    private void prepareMessageData(MetaPhoneNumber phoneNumber, Integer countryCode, String sessionId, String clientMessageUniqueId, ZonedDateTime dateTime) {
        var target = targetRepository.save(MetaTarget.builder()
                        .externalId(UUID.randomUUID())
                .metaDestination(
                        new MetaDestination()
                                .destination("12364" + clientMessageUniqueId)
                                .countryCode(countryCode)
                )
                .phoneNumber(phoneNumber)
                .build());
        when(dateTimeProvider.getNow()).thenReturn(Optional.of(dateTime));
        MetaMessage thisIsATextMessage = messageRepository.save(
                new MetaTextMessage()
                        .text("this is a text message")
                        .target(target)
                        .externalId(randomUUID())
                        .direction(MessageDirection.OUTGOING)
                        .recentStatus(StatusType.DELIVERED)
        );

        WhatsAppMessageConversation whatsAppMessageConversation = new WhatsAppMessageConversation()
                .id("1")
                .category(ConversationCategory.SERVICE)
                .expirationTimestamp(Instant.now());
        var status = new MetaMessageStatus()
                .message(thisIsATextMessage)
                .statusTimestamp(dateTime.toInstant())
                .messageStatus(StatusType.DELIVERED)
                .conversation(whatsAppMessageConversation);

        // when
        statusRepository.save(status);

    }

}
