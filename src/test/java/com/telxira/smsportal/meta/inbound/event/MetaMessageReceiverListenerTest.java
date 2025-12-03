package com.telxira.smsportal.meta.inbound.event;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTextMessage;
import com.telxira.smsportal.meta.core.usecase.ReceiveMessageUseCase;
import com.telxira.smsportal.meta.outbound.persistence.MetaAccountEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaPhoneNumberEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaTenantEntityRepository;
import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.MessageCategoryDefaultPrice;
import com.telxira.smsportal.pricing.core.model.Pricing;
import com.telxira.smsportal.pricing.core.model.PricingSchedule;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static com.telxira.smsportal.meta.core.model.MessageDirection.OUTGOING;
import static java.util.UUID.randomUUID;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@Import(MockedRabbitMqConfig.class)
class MetaMessageReceiverListenerTest {

    @Autowired
    private ApplicationEventPublisher publisher;

    @Autowired
    private MetaAccountEntityRepository accountRepository;

    @Autowired
    private MetaTenantEntityRepository tenantRepository;

    @MockBean
    private ReceiveMessageUseCase receiver;
    @Autowired
    private MetaPhoneNumberEntityRepository metaPhoneNumberEntityRepository;

    @Autowired
    private PricingRepository pricingRepository;

    @Test
    public void shouldHandleReceiveWhatsAppMessageEvent() {
        // given
        var tenantId = UUID.fromString("10000000-0000-0000-1234-000000000241");
        var tenant = tenantRepository.save(new MetaTenant().setExternalId(tenantId));
        var account = accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(WHATSAPP)
                        .businessAccountId("ba-id")
                        .accessToken("access-token")
                        .externalId(UUID.randomUUID())
                        .filteringMode(DestinationFilteringMode.DEFAULT)
                        .metaAppId("123321")
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );

        pricingRepository.save(
                Pricing.builder()
                        .schedule(new PricingSchedule(LocalDate.now().minusDays(1L), LocalDate.now().plusDays(1L)))
                        .country(new Country(48))
                        .businessAccountId("ba-id")
                        .price(
                                new MessageCategoryDefaultPrice(
                                        new BigDecimal("0.1"),
                                        new BigDecimal("0.2"),
                                        new BigDecimal("0.3"),
                                        new BigDecimal("0.4"),
                                        new BigDecimal("0.5")))
                        .build());

        var phoneNumber = metaPhoneNumberEntityRepository.save(
                new MetaPhoneNumber()
                        .externalId(randomUUID())
                        .source("fpn-id")
                        .account(account)
                        .phoneNumber("fake")
                        .name("name")
        );

        var event = new ReceiveWhatsAppMessageEvent(
                new MetaTextMessage()
                        .direction(OUTGOING)
                        .target(new MetaTarget()
                                .metaDestination(
                                        new MetaDestination()
                                                .destination("+481231232123")
                                                .countryCode(48))
                                .phoneNumber(new MetaPhoneNumber()
                                        .phoneNumber("+481231232123")
                                        .account(new MetaAccount()
                                                .channel(WHATSAPP)
                                                .filteringMode(DestinationFilteringMode.DEFAULT)
                                                .tenant(tenant))
                                        .externalId(phoneNumber.externalId())
                                        .source(phoneNumber.source())))
        );

        // when
        publisher.publishEvent(event);

        // then
        verify(receiver, timeout(1000).times(1)).receive(any(MetaPhoneNumber.class), eq(event.message()));
    }
}
