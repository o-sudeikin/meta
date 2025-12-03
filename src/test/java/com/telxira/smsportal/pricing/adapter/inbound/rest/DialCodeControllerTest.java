package com.telxira.smsportal.pricing.adapter.inbound.rest;

import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.DialCodeDto;
import com.telxira.smsportal.pricing.core.usecase.FindAllDialCodesUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.mockito.Mockito.when;

@WebFluxTest(controllers = DialCodeController.class)
class DialCodeControllerTest {

    @Autowired
    private WebTestClient webClient;

    @MockBean
    private FindAllDialCodesUseCase findAllDialCodesUseCase;

    @BeforeEach
    void setUp(){
        List<DialCodeDto> countryList = List.of(
                DialCodeDto.builder().dialCode("1").countryCode("US").countryName("United States").build(),
                DialCodeDto.builder().dialCode("44").countryCode("GB").countryName("United Kingdom").build()
        );

        when(findAllDialCodesUseCase.findAll()).thenReturn(Mono.just(countryList));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void checkDialCodesFormat(){
        var response = webClient.get()
                .uri("/api/dial-code")
                .exchange();


        // then
        response.expectStatus().isOk()
                .expectBody().json("""
                    [
                        {
                            "dialCode": "1",
                            "countryName": "United States",
                            "countryCode": "US"
                        },
                        {
                            "dialCode": "44",
                            "countryName": "United Kingdom",
                            "countryCode": "GB"
                        }
                    ]
                """);
    }

}
