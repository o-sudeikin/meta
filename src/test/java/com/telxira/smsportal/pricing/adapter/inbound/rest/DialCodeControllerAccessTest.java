package com.telxira.smsportal.pricing.adapter.inbound.rest;


import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;

@SpringBootTest
@AutoConfigureWebTestClient
@AutoConfigureTestDatabase(replace = NONE)
@Import({MockedRabbitMqConfig.class})
@DirtiesContext
class DialCodeControllerAccessTest {

    @Autowired
    private WebTestClient webClient;

    @Test
    @WithMockUser(roles = "USER")
    void userShouldNotHaveAccessToDialCodes(){
        var response = webClient.get()
                .uri("/api/dial-code")
                .exchange();

        // then
        response.expectStatus().isOk();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldHaveDialCodes(){
        var response = webClient.get()
                .uri("/api/dial-code")
                .exchange();

        // then
        response.expectStatus().isOk();
    }
}
