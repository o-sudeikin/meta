package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.pricing.adapter.inbound.rest.ContactsValidationRequest;
import com.telxira.smsportal.pricing.core.model.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(MockedRabbitMqConfig.class)
class ValidatePhoneNumbersUseCaseTest {

    @Autowired
    private ValidatePhoneNumbersUseCase validatePhoneNumbersUseCase;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    @Transactional
    void shouldReturnMissingNumbersAndCountriesWhenPricingNotExists() {
        var request = new ContactsValidationRequest(List.of(
                new ContactsValidationRequest.ContactDto("1L", "John", "Doe", "+41760000000")
        ));

        // when
        var result = validatePhoneNumbersUseCase.validate("someBusinessAccountId", request);

        // then
        result.subscribe(validatedPhoneNumbers -> {
            assertThat(validatedPhoneNumbers.phoneNumbers()).isEqualTo(1);
            assertThat(validatedPhoneNumbers.countries()).containsExactly("Switzerland");
        });
    }

    @Test
    @Transactional
    void shouldReturnEmptyWhenAllPricingExists() {
        // given
        var pricing = Pricing.builder()
                .country(new Country(48))
                .businessAccountId("someBusinessAccountId")
                .price(
                        new MessageCategoryDefaultPrice(
                                new BigDecimal("0.1"),
                                new BigDecimal("0.2"),
                                new BigDecimal("0.3"),
                                new BigDecimal("0.4"),
                                new BigDecimal("0.5")))
                .schedule(new PricingSchedule(
                        LocalDate.of(2023, 1, 1),
                        LocalDate.of(2222, 1, 1)))
                .build();
        entityManager.persist(pricing);

        var request = new ContactsValidationRequest(List.of(
                new ContactsValidationRequest.ContactDto("1L", "Alice", "Smith", "+48760000000")
        ));

        // when
        var result = validatePhoneNumbersUseCase.validate("someBusinessAccountId", request);

        // then
        result.subscribe(validatedPhoneNumbers -> {
            assertThat(validatedPhoneNumbers.phoneNumbers()).isZero();
            assertThat(validatedPhoneNumbers.countries()).isEmpty();
        });
    }

    @Test
    @Transactional
    void shouldReturnUnknownWhenDialCodeNotFoundInDictionary() {
        // given
        var request = new ContactsValidationRequest(List.of(
                new ContactsValidationRequest.ContactDto("1L", "Tom", "Hanks", "+00760000000")
        ));

        // when
        var result = validatePhoneNumbersUseCase.validate("someBusinessAccountId", request);

        // then
        result.subscribe(validatedPhoneNumbers -> {
            assertThat(validatedPhoneNumbers.phoneNumbers()).isEqualTo(1);
            assertThat(validatedPhoneNumbers.countries()).containsExactly("Unknown");
        });
    }

    @Test
    @Transactional
    void shouldReturnMultipleMissingNumbersAndCountries() {
        // given
        var pricingFor45 = Pricing.builder()
                .country(new Country(45))
                .businessAccountId("someBusinessAccountId")
                .price(
                        new MessageCategoryDefaultPrice(
                                new BigDecimal("0.1"),
                                new BigDecimal("0.2"),
                                new BigDecimal("0.3"),
                                new BigDecimal("0.4"),
                                new BigDecimal("0.5")))
                .schedule(new PricingSchedule(
                        LocalDate.of(2023, 1, 1),
                        LocalDate.of(2222, 1, 1)))
                .build();
        entityManager.persist(pricingFor45);

        var request = new ContactsValidationRequest(List.of(
                new ContactsValidationRequest.ContactDto("1L", "Anna", "Muller", "+45760000000"),
                new ContactsValidationRequest.ContactDto("2L", "Jan", "Kowalski", "+48760000000")
        ));

        // when
        var result = validatePhoneNumbersUseCase.validate("someBusinessAccountId", request);

        // then
        result.subscribe(validatedPhoneNumbers -> {
            assertThat(validatedPhoneNumbers.phoneNumbers()).isEqualTo(2);
            assertThat(validatedPhoneNumbers.countries()).containsExactly("Unknown", "Poland");
        });
    }

    @Test
    @Transactional
    void shouldReturnMultipleCountriesWithEqualDialCode() {
        // given
        var pricingFor45 = Pricing.builder()
                .country(new Country(45))
                .businessAccountId("someBusinessAccountId")
                .price(
                        new MessageCategoryDefaultPrice(
                                new BigDecimal("0.1"),
                                new BigDecimal("0.2"),
                                new BigDecimal("0.3"),
                                new BigDecimal("0.4"),
                                new BigDecimal("0.5")))
                .schedule(new PricingSchedule(
                        LocalDate.of(2023, 1, 1),
                        LocalDate.of(2222, 1, 1)))
                .build();
        entityManager.persist(pricingFor45);

        var request = new ContactsValidationRequest(List.of(
                new ContactsValidationRequest.ContactDto("1L", "Anna", "Muller", "+15760000000")
        ));

        // when
        var result = validatePhoneNumbersUseCase.validate("someBusinessAccountId", request);

        // then
        result.subscribe(validatedPhoneNumbers -> {
            assertThat(validatedPhoneNumbers.phoneNumbers()).isEqualTo(1);
            assertThat(validatedPhoneNumbers.countries()).containsExactly("Canada/USA");
        });
    }

    @Test
    @Transactional
    void shouldReturnNumberWhenActivePricingBanned() {
        // given
        var pricing = Pricing.builder()
                .country(new Country(48))
                .businessAccountId("someBusinessAccountId")
                .price(
                        new MessageCategoryDefaultPrice(
                                new BigDecimal("0.1"),
                                new BigDecimal("0.2"),
                                new BigDecimal("0.3"),
                                new BigDecimal("0.4"),
                                new BigDecimal("0.5")))
                .schedule(new PricingSchedule(
                        LocalDate.of(2023, 1, 1),
                        LocalDate.of(2222, 1, 1)))
                .build();
        entityManager.persist(pricing);

        BannedCountry bannedCountry = BannedCountry.builder()
                .country(new Country(48))
                .businessAccountId("someBusinessAccountId")
                .build();
        entityManager.persist(bannedCountry);

        var request = new ContactsValidationRequest(List.of(
                new ContactsValidationRequest.ContactDto("1L", "Alice", "Smith", "+48760000000")
        ));

        // when
        var result = validatePhoneNumbersUseCase.validate("someBusinessAccountId", request);

        // then
        result.subscribe(validatedPhoneNumbers -> {
            assertThat(validatedPhoneNumbers.phoneNumbers()).isEqualTo(1);
            assertThat(validatedPhoneNumbers.countries()).containsExactly("Poland");
        });
    }

}