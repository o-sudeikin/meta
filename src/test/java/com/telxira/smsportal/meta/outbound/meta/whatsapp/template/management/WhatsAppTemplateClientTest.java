package com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management;

import com.telxira.smsportal.meta.outbound.meta.whatsapp.WhatsAppRestClient;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.SendTemplateResponse;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.MessageTemplateRegistrationRequest;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.TemplateCategory;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.WhatsAppTemplateLanguageType;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.WhatsAppTemplateRegisterRequest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class WhatsAppTemplateClientTest {

    @Mock
    private WhatsAppRestClient restClient;

    @InjectMocks
    private WhatsAppTemplateClient whatsAppTemplateClient;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void registerTemplateShouldSetAllowCategoryChangeToTrue() {
        // do not set allowCategoryChange because it is set to true by default in client
        MessageTemplateRegistrationRequest templateRequest = MessageTemplateRegistrationRequest.builder()
                .name("test_name")
                .language(WhatsAppTemplateLanguageType.EN)
                .category(TemplateCategory.AUTHENTICATION)
                .components(List.of())
                .build();

        WhatsAppTemplateRegisterRequest request = WhatsAppTemplateRegisterRequest.builder()
                .accessToken("dummyToken")
                .whatsAppBusinessAccountId("dummyAccountId")
                .templateRequest(templateRequest)
                .build();

        SendTemplateResponse sendTemplateResponse = SendTemplateResponse.builder()
                .build();

        when(restClient.registerTemplate(any(), any(), any())).thenReturn(Mono.just(sendTemplateResponse));

        whatsAppTemplateClient.registerTemplate(request).block();

        ArgumentCaptor<MessageTemplateRegistrationRequest> captor = ArgumentCaptor.forClass(MessageTemplateRegistrationRequest.class);
        verify(restClient).registerTemplate(any(), any(), captor.capture());

        MessageTemplateRegistrationRequest capturedRequest = captor.getValue();
        assertTrue(capturedRequest.allowCategoryChange(), "allowCategoryChange should be true");
        Assertions.assertEquals("test_name", capturedRequest.name());
        Assertions.assertEquals(WhatsAppTemplateLanguageType.EN, capturedRequest.language());
        Assertions.assertEquals(TemplateCategory.AUTHENTICATION, capturedRequest.category());
    }
}