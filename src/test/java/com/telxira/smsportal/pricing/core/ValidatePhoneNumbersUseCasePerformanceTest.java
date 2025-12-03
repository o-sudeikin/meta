package com.telxira.smsportal.pricing.core;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.DictionaryDialCode;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.require.DictionaryDialCodesRepository;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.pricing.adapter.inbound.rest.ContactsValidationRequest;
import com.telxira.smsportal.pricing.core.model.*;
import com.telxira.smsportal.pricing.core.port.outbound.BannedCountryRepository;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import com.telxira.smsportal.pricing.core.service.DialCodeService;
import com.telxira.smsportal.pricing.core.usecase.ValidatePhoneNumbersUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.IntStream;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class ValidatePhoneNumbersUseCasePerformanceTest {
    @Mock
    private DictionaryDialCodesRepository dicDialCodesRepository;

    @Mock
    private BannedCountryRepository bannedCountryRepository;

    @Mock
    private PricingRepository pricingRepository;

    @Mock
    private MetaAccountRepository metaAccountRepository;

    @Mock
    private DialCodeService dialCodeService;

    @InjectMocks
    private ValidatePhoneNumbersUseCase validatePhoneNumbersUseCase;

    private final ObjectMapper mapper = new ObjectMapper();
    private static final List<String> BUSINESS_ACCOUNTS = List.of("business1", "business2", "business3");
    private List<DictionaryDialCode> dictionaryDialCodes = new ArrayList<>();

    @BeforeEach
    void setUp() throws IOException {
        MockitoAnnotations.openMocks(this);

        dictionaryDialCodes = loadDictionaryDialCodes();
        when(dicDialCodesRepository.findAll()).thenReturn(dictionaryDialCodes);
        when(dialCodeService.findDialCodeFromPhoneNumber(anyString(), anyList()))
                .thenAnswer(invocation -> {
                    String phone = invocation.getArgument(0);
                    return dictionaryDialCodes.stream()
                            .filter(ddc -> phone.startsWith("+" + ddc.getDialCode()))
                            .findFirst()
                            .orElse(null);
                });

        BUSINESS_ACCOUNTS.forEach(businessAccount -> {
            List<Pricing> pricings = dictionaryDialCodes.stream()
                    .map(dialCode -> Pricing.builder()
                            .country(new Country(Integer.parseInt(dialCode.getDialCode())))
                            .businessAccountId(businessAccount)
                            .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE))
                            .schedule(new PricingSchedule(LocalDate.of(2024, 10, 10), LocalDate.of(2222, 12, 22)))
                            .build())
                    .toList();
            when(pricingRepository.findActiveForBusinessAccountId(businessAccount)).thenReturn(pricings);
            when(bannedCountryRepository.findAll(new RetrieveAllBannedCountriesQuery(businessAccount))).thenReturn(Collections.emptyList());
            when(metaAccountRepository.findByBusinessAccountId(businessAccount))
                    .thenReturn(Optional.of(MetaAccount.builder()
                            .channel(ChannelType.valueOf(ChannelType.WHATSAPP.name()))
                            .name("test")
                            .businessAccountId(businessAccount)
                            .accessToken("access token")
                            .externalId(UUID.randomUUID())
                            .webhookVerifyToken("webhookVerifyToken")
                            .metaAppId("metaAppId")
                            .appId("appId")
                            .build()));
        });
    }

    @Test
    void shouldReduceDatabaseQueriesTest() {
        List<ContactsValidationRequest.ContactDto> contacts = generateTestContacts();
        ContactsValidationRequest request = new ContactsValidationRequest(contacts);

        BUSINESS_ACCOUNTS.forEach(businessAccount -> {
            validatePhoneNumbersUseCase.validate(businessAccount, request);
            verify(pricingRepository, times(1)).findActiveForBusinessAccountId(businessAccount);
        });

    }

    private List<ContactsValidationRequest.ContactDto> generateTestContacts() {
        Random random = new Random();
        return IntStream.range(1, 2000 + 1)
                .mapToObj(i -> {
                    String countryCode = dictionaryDialCodes.get(random.nextInt(dictionaryDialCodes.size())).getDialCode();
                    String businessAccountId = BUSINESS_ACCOUNTS.get(random.nextInt(BUSINESS_ACCOUNTS.size()));
                    return new ContactsValidationRequest.ContactDto(
                            businessAccountId,
                            "First" + i, "Last" + i, "+" + countryCode + i + "60000000"
                    );
                })
                .toList();
    }

    private List<DictionaryDialCode> loadDictionaryDialCodes() throws IOException {
        return mapper.readValue(ValidatePhoneNumbersUseCasePerformanceTest.class
                .getResourceAsStream("/dictionary/countries_dictionary.json"), new TypeReference<>() {
        });
    }

}
