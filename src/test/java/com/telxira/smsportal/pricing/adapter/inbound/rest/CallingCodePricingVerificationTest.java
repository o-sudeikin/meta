package com.telxira.smsportal.pricing.adapter.inbound.rest;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.pricing.core.ValidatedPhoneNumbers;
import com.telxira.smsportal.pricing.core.usecase.ValidatePhoneNumbersUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@WithMockUser(roles = "USER")
@AutoConfigureWebTestClient
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DirtiesContext
@Import(MockedRabbitMqConfig.class)
class CallingCodePricingVerificationTest {
    private static final String BASE_URL = "/api/pricing/{businessAccountId}/verification";

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private ValidatePhoneNumbersUseCase validatePhoneNumbersUseCase;

    @Test
    void shouldReturnValidatedPhoneNumbers() {
        // given
        var businessAccountId = "businessAccountId";

        // and
        var requestJson = """
                    {
                       "contacts": [
                         {
                           "id": 1,
                           "firstName": "John",
                           "lastName": "Doe",
                           "mobilePhone": "+41760000000"
                         },
                         {
                           "id": 2,
                           "firstName": "Alice",
                           "lastName": "Smith",
                           "mobilePhone": "+48555000000"
                         }
                       ]
                    }
                """;

        var validatedResult = new ValidatedPhoneNumbers(
                1,
                List.of("Poland")
        );

        when(validatePhoneNumbersUseCase.validate(
                eq(businessAccountId),
                any(ContactsValidationRequest.class))
        ).thenReturn(Mono.just(validatedResult));

        // when
        var response = webTestClient.post()
                .uri(BASE_URL, businessAccountId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestJson)
                .exchange();

        // then
        response.expectStatus().isOk()
                .expectBody()
                .jsonPath("$.phoneNumbers").isEqualTo(1)
                .jsonPath("$.countries[0]").isEqualTo("Poland");
    }

    @Test
    void shouldReturnZeroWhenNoMissingPricingNumbers() {
        // given
        var businessAccountId = "anotherBusinessAccountId";

        // and
        var requestJson = """
                    {
                       "contacts": [
                         {
                           "id": 3,
                           "firstName": "Bob",
                           "lastName": "Marley",
                           "mobilePhone": "+41761234567"
                         }
                       ]
                    }
                """;

        var validatedResult = new ValidatedPhoneNumbers(
                0,
                List.of()
        );

        when(validatePhoneNumbersUseCase.validate(
                eq(businessAccountId),
                any(ContactsValidationRequest.class))
        ).thenReturn(Mono.just(validatedResult));

        // when
        var response = webTestClient.post()
                .uri(BASE_URL, businessAccountId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestJson)
                .exchange();

        // then
        response.expectStatus().isOk()
                .expectBody()
                .jsonPath("$.phoneNumbers").isEqualTo(0)
                .jsonPath("$.countries").isArray()
                .jsonPath("$.countries.length()").isEqualTo(0);
    }

    @Test
    void shouldHandleMultipleCountries() {
        // given
        var businessAccountId = "multiBA";

        // and
        var requestJson = """
                    {
                       "contacts": [
                         {
                           "id": 10,
                           "firstName": "Anna",
                           "lastName": "Muller",
                           "mobilePhone": "+41769999999"
                         },
                         {
                           "id": 11,
                           "firstName": "Jan",
                           "lastName": "Kowalski",
                           "mobilePhone": "+48555111111"
                         }
                       ]
                    }
                """;

        var validatedResult = new ValidatedPhoneNumbers(
                1,
                List.of("Switzerland", "Poland")
        );

        when(validatePhoneNumbersUseCase.validate(
                eq(businessAccountId),
                any(ContactsValidationRequest.class))
        ).thenReturn(Mono.just(validatedResult));

        // when
        var response = webTestClient.post()
                .uri(BASE_URL, businessAccountId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestJson)
                .exchange();

        // then
        response.expectStatus().isOk()
                .expectBody()
                .jsonPath("$.phoneNumbers").isEqualTo(1)
                .jsonPath("$.countries[0]").isEqualTo("Switzerland")
                .jsonPath("$.countries[1]").isEqualTo("Poland");
    }
}