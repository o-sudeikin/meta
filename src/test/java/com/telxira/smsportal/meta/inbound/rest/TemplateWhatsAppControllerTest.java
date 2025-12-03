package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.WhatsAppTemplate;
import com.telxira.smsportal.meta.core.usecase.RegisterTemplateUseCase;
import com.telxira.smsportal.meta.expose.WhatsAppTemplateUpdateData;
import com.telxira.smsportal.meta.expose.typed.template.WhatsAppParameterType;
import com.telxira.smsportal.meta.expose.typed.template.WhatsAppRegisterComponentType;
import com.telxira.smsportal.meta.expose.typed.template.component.register.WhatsAppRegisterTemplateBodyComponent;
import com.telxira.smsportal.meta.expose.typed.template.component.register.example.WhatsAppRegisterBodyTemplateComponentExample;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.reactive.ReactiveSecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static com.telxira.smsportal.meta.expose.typed.template.WhatsAppParameterType.TEXT;
import static com.telxira.smsportal.meta.expose.typed.template.WhatsAppRegisterComponentType.BODY;
import static com.telxira.smsportal.meta.expose.typed.template.WhatsAppRegisterComponentType.BUTTONS;
import static com.telxira.smsportal.meta.expose.typed.template.WhatsAppRegisterComponentType.FOOTER;
import static com.telxira.smsportal.meta.expose.typed.template.WhatsAppRegisterComponentType.HEADER;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@WebFluxTest(
        controllers = TemplateWhatsAppController.class,
        excludeAutoConfiguration = ReactiveSecurityAutoConfiguration.class
)
class TemplateWhatsAppControllerTest {

    @MockBean
    private RegisterTemplateUseCase templateService;

    @Autowired
    private WebTestClient webClient;

    @Test
    void testCreateTemplateWithComponentTypeBody() {
        // given
        WhatsAppTemplate createdTemplate = createTemplateWithComponentType(BODY);
        when(templateService.createTemplate(any())).thenReturn(Mono.just(createdTemplate));

        webClient
                // when
                .post()
                .uri("/api/templates")
                .contentType(APPLICATION_JSON)
                .bodyValue("""
                        {
                            "externalAccountId": "24658274-b45c-4a89-b4d6-206599258875",
                            "message": {
                                "name": "SampleTemplateBody",
                                "language": "en",
                                "category": "UTILITY",
                                "components": [
                                    {
                                        "text": "SampleBodyText",
                                        "example": {
                                            "body_text": [
                                                [
                                                    "Line 1"
                                                ]
                                            ]
                                        },
                                        "type": "BODY"
                                    }
                                ]
                            }
                        }
                        """)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody().json("""
                    {
                      "externalId": "6c091838-cca6-49ae-8187-e63f97775ffe",
                      "name": "SampleTemplateBODY",
                      "whatsappMessageTemplateId": "MessageTemplateIdBODY",
                      "languageType": "en",
                      "category": "AUTHENTICATION",
                      "status": "active"
                    }
                """);
    }

    @Test
    void testCreateTemplateWithComponentTypeHeader() {
        // given
        WhatsAppTemplate createdTemplate = createTemplateWithComponentType(HEADER);
        when(templateService.createTemplate(any())).thenReturn(Mono.just(createdTemplate));

        webClient
                // when
                .post()
                .uri("/api/templates")
                .contentType(APPLICATION_JSON)
                .bodyValue("""
                        {
                            "externalAccountId": "24658274-b45c-4a89-b4d6-206599258875",
                            "message": {
                                "name": "SampleTemplateButton",
                                "language": "en",
                                "category": "UTILITY",
                                "components": [
                                    {
                                        "text": "SampleButtonText",
                                        "buttons": [
                                            {
                                                "text": "SampleTextButton",
                                                "phone_number": "1234567890",
                                                "type": "PHONE_NUMBER"
                                            }
                                        ],
                                        "type": "BUTTONS"
                                    }
                                ]
                            }
                        }
                        """)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody().json("""
                    {
                      "externalId": "6c091838-cca6-49ae-8187-e63f97775ffe",
                      "name": "SampleTemplateHEADER",
                      "whatsappMessageTemplateId": "MessageTemplateIdHEADER",
                      "languageType": "en",
                      "category": "AUTHENTICATION",
                      "status": "active"
                    }
                """);
    }

    @Test
    void testCreateTemplateWithComponentTypeFooter() {
        // given
        WhatsAppTemplate createdTemplate = createTemplateWithComponentType(FOOTER);
        when(templateService.createTemplate(any())).thenReturn(Mono.just(createdTemplate));

        webClient
                // when
                .post()
                .uri("/api/templates")
                .contentType(APPLICATION_JSON)
                .bodyValue("""
                        {
                             "template_id": 1,
                             "message": {
                                 "category": null,
                                 "components": [
                                     {
                                         "text": "SampleBodyText",
                                         "example": {
                                             "body_text": [
                                                 [
                                                     "Line 1"
                                                 ]
                                             ]
                                         },
                                         "type": "BODY"
                                     }
                                 ]
                             }
                        }
                        """)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody().json("""
                    {
                      "externalId": "6c091838-cca6-49ae-8187-e63f97775ffe",
                      "name": "SampleTemplateFOOTER",
                      "whatsappMessageTemplateId": "MessageTemplateIdFOOTER",
                      "languageType": "en",
                      "category": "AUTHENTICATION",
                      "status": "active"
                    }
                """);
    }

    @Test
    void testCreateTemplateWithComponentTypeButtons() {
        // given
        WhatsAppTemplate createdTemplate = createTemplateWithComponentType(BUTTONS);
        when(templateService.createTemplate(any())).thenReturn(Mono.just(createdTemplate));

        webClient
                // when
                .post()
                .uri("/api/templates")
                .contentType(APPLICATION_JSON)
                .bodyValue("""
                        {
                            "externalAccountId": "24658274-b45c-4a89-b4d6-206599258875",
                            "message": {
                                "name": "SampleTemplateButtons",
                                "language": "en",
                                "category": "UTILITY",
                                "components": [
                                    {
                                        "text": "SampleButtonText",
                                        "buttons": [
                                            {
                                                "text": "SampleTextButton",
                                                "phone_number": "1234567890",
                                                "type": "PHONE_NUMBER"
                                            }
                                        ],
                                        "type": "BUTTONS"
                                    }
                                ]
                            }
                        }
                        """)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody().json("""
                    {
                      "externalId": "6c091838-cca6-49ae-8187-e63f97775ffe",
                      "name": "SampleTemplateBUTTONS",
                      "whatsappMessageTemplateId": "MessageTemplateIdBUTTONS",
                      "languageType": "en",
                      "category": "AUTHENTICATION",
                      "status": "active"
                    }
                """);
    }

    @Test
    void testCreateTemplateWithButtonOfTypeText() {
        // given
        WhatsAppTemplate createdTemplate = createTemplateWithButton(TEXT);
        when(templateService.createTemplate(any())).thenReturn(Mono.just(createdTemplate));

        webClient
                // when
                .post()
                .uri("/api/templates")
                .contentType(APPLICATION_JSON)
                .bodyValue("""
                        {
                            "template_id": 1,
                            "message": {
                                "category": "UTILITY",
                                "components": null
                            }
                        }
                        """)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody().json("""
                    {
                      "externalId": "9d26350e-a795-452e-bb66-7814522d605e",
                      "name": "SampleTemplateTEXT",
                      "whatsappMessageTemplateId": "MessageTemplateIdTEXT",
                      "languageType": "en",
                      "category": "AUTHENTICATION",
                      "status": "active"
                    }
                """);
    }


    @Test
    void testUpdateTemplateCategory() {
        // given
        UUID uuid = UUID.randomUUID();
        WhatsAppTemplateUpdateData templateDataToUpdate = WhatsAppTemplateUpdateData.builder()
                .templateId(uuid)
                .message(MessageTemplateUpdateRequest.builder()
                        .category(TemplateCategory.UTILITY)
                        .build())
                .build();
        UpdateTemplateResponse updateResponse = UpdateTemplateResponse.builder().success(true).build();

        when(templateService.updateTemplate(uuid, templateDataToUpdate)).thenReturn(Mono.just(updateResponse));

        webClient
                // when
                .put()
                .uri("/api/templates/{templateExternalId}", uuid)
                .contentType(APPLICATION_JSON)
                .bodyValue("""
                        {
                            "externalAccountId": "de23be49-b0d6-4cf6-9b63-ccacff12784c",
                            "message": {
                                "name": "SampleTemplateFooter",
                                "language": "en",
                                "category": "UTILITY",
                                "components": [
                                    {
                                        "text": "SampleFooterText",
                                        "type": "FOOTER"
                                    }
                                ]
                            }
                        }
                        """)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody().isEmpty();
    }


    @Test
    void testUpdateTemplateComponents() {
        // given
        UUID uuid = UUID.randomUUID();
        WhatsAppTemplateUpdateData templateDataToUpdate = WhatsAppTemplateUpdateData.builder()
                .templateId(uuid)
                .message(MessageTemplateUpdateRequest.builder()
                        .components(List.of(createWhatsAppRegisterTemplateBodyComponent()))
                        .build())
                .build();
        UpdateTemplateResponse updateResponse = UpdateTemplateResponse.builder().success(true).build();

        when(templateService.updateTemplate(uuid, templateDataToUpdate)).thenReturn(Mono.just(updateResponse));

        webClient
                // when
                .put()
                .uri("/api/templates/{templateExternalId}", uuid)
                .contentType(APPLICATION_JSON)
                .bodyValue("""
                        {
                        	"externalAccountId": "20113ccc-cd26-4357-be6e-1ff27838dcc8",
                        	"message": {
                        		"name": "SampleTemplateHeader",
                        		"language": "en",
                        		"category": "UTILITY",
                        		"components": [
                        			{
                        				"text": "SampleHeaderText",
                        				"example": {
                        					"headerHandle": [
                        						"Header Handle 1"
                        					],
                        					"headerText": [
                        						"Header Text 1"
                        					]
                        				},
                        				"format": "TEXT",
                        				"type": "HEADER"
                        			}
                        		]
                        	}
                        }
                        """)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody().isEmpty();
    }

    @Test
    void testCreateAuthorizationTemplateWithOtpTypeButtons() {
        // given
        WhatsAppTemplate createdTemplate = createTemplateWithComponentType(HEADER);
        when(templateService.createTemplate(any())).thenReturn(Mono.just(createdTemplate));

        webClient
                // when
                .post()
                .uri("/api/templates")
                .contentType(APPLICATION_JSON)
                .bodyValue("""
                        {
                           "externalAccountId":"34574b02-df0a-4629-a523-30c20808ac94",
                           "message":{
                              "name":"Authenticaion",
                              "language":"pl",
                              "category":"AUTHENTICATION",
                              "components":[
                                 {
                                    "type":"BUTTONS",
                                    "buttons":[
                                       {
                                          "type":"OTP",
                                          "otp_type":"copyCode",
                                          "text":"12345"
                                       }
                                    ]
                                 }
                              ]
                           }
                        }
                        """)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody().json("""
                    {
                      "externalId": "6c091838-cca6-49ae-8187-e63f97775ffe",
                      "name": "SampleTemplateHEADER",
                      "whatsappMessageTemplateId": "MessageTemplateIdHEADER",
                      "languageType": "en",
                      "category": "AUTHENTICATION",
                      "status": "active"
                    }
                """);
    }

    private WhatsAppTemplate createTemplateWithComponentType(WhatsAppRegisterComponentType componentType) {
        return new WhatsAppTemplate()
                .id(1L)
                .externalId(UUID.fromString("6c091838-cca6-49ae-8187-e63f97775ffe"))
                .name("SampleTemplate" + componentType.toString())
                .whatsAppMessageTemplateId("MessageTemplateId" + componentType)
                .account(createWhatsAppAccount())
                .languageType(WhatsAppTemplateLanguageType.EN)
                .category(TemplateCategory.AUTHENTICATION)
                .status("active");
    }

    private WhatsAppTemplate createTemplateWithButton(WhatsAppParameterType buttonType) {
        return new WhatsAppTemplate()
                .id(1L)
                .externalId(UUID.fromString("9d26350e-a795-452e-bb66-7814522d605e"))
                .name("SampleTemplate" + buttonType.toString())
                .whatsAppMessageTemplateId("MessageTemplateId" + buttonType)
                .account(createWhatsAppAccount())
                .languageType(WhatsAppTemplateLanguageType.EN)
                .category(TemplateCategory.AUTHENTICATION)
                .status("active");
    }

    private WhatsAppRegisterTemplateBodyComponent createWhatsAppRegisterTemplateBodyComponent() {
        WhatsAppRegisterTemplateBodyComponent bodyComponent = new WhatsAppRegisterTemplateBodyComponent();
        bodyComponent.setText("SampleBodyText");
        bodyComponent.setType(BODY);
        bodyComponent.setExample(createWhatsAppRegisterBodyTemplateComponentExample());
        return bodyComponent;


    }

    private MetaAccount createWhatsAppAccount() {
        return MetaAccount.builder()
                .id(1L)
                .businessAccountId("BusinessAccountId")
                .accessToken("AccessToken")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    private WhatsAppRegisterBodyTemplateComponentExample createWhatsAppRegisterBodyTemplateComponentExample() {
        List<List<String>> bodyText = new ArrayList<>();
        bodyText.add(List.of("Line 1"));
        WhatsAppRegisterBodyTemplateComponentExample whatsAppRegisterBodyTemplateComponentExample = new WhatsAppRegisterBodyTemplateComponentExample();
        whatsAppRegisterBodyTemplateComponentExample.setBody_text(bodyText);
        return whatsAppRegisterBodyTemplateComponentExample;
    }
}
