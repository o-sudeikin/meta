package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.core.usecase.RegisterTemplateUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.reactive.ReactiveSecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.reactive.server.WebTestClient;

@WebFluxTest(
        controllers = WhatsAppTemplateController.class,
        excludeAutoConfiguration = ReactiveSecurityAutoConfiguration.class
)
class WhatsAppTemplateControllerTest {

    @Autowired
    private WebTestClient webClient;

    @MockBean
    private RegisterTemplateUseCase templateService;

    @Test
    void shouldDeleteTemplate() {

        //accountExternalId and TemplateName are not unique

        // given
//        UUID accountExternalId = randomUUID();
//        String templateName = "template_name";
//        when(templateService.deleteTemplate(accountExternalId, templateName)).thenReturn(Mono.just("ok"));
//
//        webClient
//                // when
//                .delete()
//                .uri("/api/templates/{accountExternalId}/name/{templateName}", accountExternalId.toString(), templateName)
//                .exchange()
//                //then
//                .expectStatus().isOk();
    }
}
