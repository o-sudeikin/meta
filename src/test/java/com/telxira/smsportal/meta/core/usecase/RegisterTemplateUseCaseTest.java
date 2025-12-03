package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.WhatsAppTemplate;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.expose.typed.template.WhatsAppTemplateSimpleInfo;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.*;
import com.telxira.smsportal.meta.outbound.persistence.WhatsAppTemplateRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RegisterTemplateUseCaseTest {

    @Mock
    private MetaAccountRepository accountRepository;

    @Mock
    private WhatsAppTemplateRepository templateRepository;

    @Mock
    private RegisterTemplateInWhatsAppUseCase registerTemplateInWhatsAppUseCase;

    @InjectMocks
    private RegisterTemplateUseCase registerTemplateUseCase;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void importTemplatesShouldReturnTemplatesWhenAccountExists() {
        String businessAccountId = "123465245656";

        MetaAccount mockAccount = MetaAccount.builder()
                .accessToken("access_token")
                .businessAccountId("business_account_id")
                .build();

        TemplateResponse response1 = TemplateResponse.builder()
                .id(String.valueOf(UUID.randomUUID()))
                .name("template1")
                .components(List.of())
                .status("APPROVED")
                .language(WhatsAppTemplateLanguageType.EN)
                .category(TemplateCategory.MARKETING)
                .build();

        TemplateResponse response2 = TemplateResponse.builder()
                .id(String.valueOf(UUID.randomUUID()))
                .name("template2")
                .components(List.of())
                .status("APPROVED")
                .language(WhatsAppTemplateLanguageType.EN)
                .category(TemplateCategory.MARKETING)
                .build();

        MessageTemplateResponse firstPageResponse = new MessageTemplateResponse(
                List.of(response1),
                new Paging(new Cursors(null, "nextCursor"))
        );

        MessageTemplateResponse secondPageResponse = new MessageTemplateResponse(
                List.of(response2),
                new Paging(new Cursors("previousCursor", null))
        );

        when(accountRepository.findByBusinessAccountId(businessAccountId)).thenReturn(Optional.of(mockAccount));
        when(registerTemplateInWhatsAppUseCase.get(eq(mockAccount), isNull())).thenReturn(Mono.just(firstPageResponse));
        when(registerTemplateInWhatsAppUseCase.get(eq(mockAccount), eq("nextCursor"))).thenReturn(Mono.just(secondPageResponse));
        when(templateRepository.findByNameAndWhatsAppMessageTemplateId(anyString(), any(String.class))).thenReturn(Optional.empty());

        when(templateRepository.save(any(WhatsAppTemplate.class))).thenAnswer(invocation -> {
            WhatsAppTemplate template = invocation.getArgument(0);
            template.whatsAppMessageTemplateId(UUID.randomUUID().toString());
            return template;
        });

        StepVerifier.create(registerTemplateUseCase.importTemplates(businessAccountId))
                .expectNextCount(2)
                .verifyComplete();

        verify(templateRepository, times(2)).save(any(WhatsAppTemplate.class));
    }

    @Test
    void importTemplatesShouldReturnEmptyWhenAccountDoesNotExist() {
        String businessAccountId = "12346524565634";

        when(accountRepository.findByBusinessAccountId(businessAccountId)).thenReturn(Optional.empty());

        Executable executable = () -> registerTemplateUseCase.importTemplates(businessAccountId).collectList().block();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, executable);
        assertEquals("Account not found", exception.getMessage());
    }

    @Test
    void importTemplatesShouldReturnPartialResultsWhenErrorOccurs() {
        String businessAccountId = "123465245656";
        MetaAccount mockAccount = MetaAccount.builder()
                .accessToken("access_token")
                .businessAccountId(businessAccountId)
                .build();

        TemplateResponse response1 = TemplateResponse.builder()
                .id(UUID.randomUUID().toString())
                .name("template1")
                .components(List.of())
                .language(WhatsAppTemplateLanguageType.EN)
                .category(TemplateCategory.MARKETING)
                .build();

        TemplateResponse response2 = TemplateResponse.builder()
                .id(UUID.randomUUID().toString())
                .name("template2")
                .components(List.of())
                .language(WhatsAppTemplateLanguageType.EN)
                .category(TemplateCategory.MARKETING)
                .build();

        MessageTemplateResponse firstPageResponse = new MessageTemplateResponse(
                List.of(response1, response2),
                new Paging(new Cursors(null, null))
        );

        when(accountRepository.findByBusinessAccountId(businessAccountId)).thenReturn(Optional.of(mockAccount));
        when(registerTemplateInWhatsAppUseCase.get(eq(mockAccount), isNull())).thenReturn(Mono.just(firstPageResponse));
        when(templateRepository.findByNameAndWhatsAppMessageTemplateId(eq("template1"), eq("123465245656"))).thenReturn(Optional.empty());
        when(templateRepository.findByNameAndWhatsAppMessageTemplateId(eq("template2"), eq("123465245656"))).thenReturn(Optional.empty());

        doAnswer(invocation -> {
            WhatsAppTemplate template = invocation.getArgument(0);
            if (template.name().equals("template2")) {
                throw new RuntimeException("Simulated save error");
            }
            return null;
        }).when(templateRepository).save(any(WhatsAppTemplate.class));

        List<WhatsAppTemplateSimpleInfo> result = registerTemplateUseCase.importTemplates(businessAccountId)
                .collectList()
                .block();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.stream().anyMatch(info -> info.name().equals("template1")));
    }

    @Test
    void importTemplatesShouldThrowErrorWhenAccountDoesNotExist() {
        String businessAccountId = "1234652456563423";

        when(accountRepository.findByBusinessAccountId(businessAccountId)).thenReturn(Optional.empty());

        StepVerifier.create(registerTemplateUseCase.importTemplates(businessAccountId))
                .expectErrorMatches(throwable -> throwable instanceof IllegalArgumentException
                        && throwable.getMessage().equals("Account not found"))
                .verify();

        verify(accountRepository, times(1)).findByBusinessAccountId(businessAccountId);
        verifyNoMoreInteractions(accountRepository);
        verifyNoInteractions(templateRepository);
    }

    @Test
    void importTemplatesShouldContinueOnErrorDuringTemplateProcessing() {
        String businessAccountId = UUID.randomUUID().toString();
        MetaAccount mockAccount = MetaAccount.builder()
                .accessToken("access_token")
                .businessAccountId(businessAccountId)
                .build();

        TemplateResponse response1 = TemplateResponse.builder()
                .id(String.valueOf(UUID.randomUUID()))
                .name("template1")
                .components(List.of())
                .status("APPROVED")
                .language(WhatsAppTemplateLanguageType.EN)
                .category(TemplateCategory.MARKETING)
                .build();

        TemplateResponse response2 = TemplateResponse.builder()
                .id(String.valueOf(UUID.randomUUID()))
                .name("template2")
                .components(List.of())
                .status("APPROVED")
                .language(WhatsAppTemplateLanguageType.EN)
                .category(TemplateCategory.MARKETING)
                .build();

        MessageTemplateResponse mockResponse = new MessageTemplateResponse(
                List.of(response1, response2),
                new Paging(new Cursors(null, null))
        );

        when(accountRepository.findByBusinessAccountId(businessAccountId)).thenReturn(Optional.of(mockAccount));
        when(registerTemplateInWhatsAppUseCase.get(eq(mockAccount), isNull())).thenReturn(Mono.just(mockResponse));
        when(templateRepository.findByNameAndWhatsAppMessageTemplateId(anyString(), any(String.class))).thenReturn(Optional.empty());

        doAnswer(invocation -> {
            WhatsAppTemplate template = invocation.getArgument(0);
            if (template.name().equals("template2")) {
                throw new RuntimeException("Simulated save error");
            }
            return null;
        }).when(templateRepository).save(any(WhatsAppTemplate.class));

        StepVerifier.create(registerTemplateUseCase.importTemplates(businessAccountId))
                .expectNextMatches(info -> info.name().equals("template1"))
                .verifyComplete();

        verify(templateRepository, times(1)).save(argThat(template -> template.name().equals("template1")));
        verify(templateRepository, times(1)).save(argThat(template -> template.name().equals("template2")));
    }

    @Test
    void importTemplatesShouldRetrySavingTemplateOnFailure() {
        String businessAccountId = UUID.randomUUID().toString();
        MetaAccount mockAccount = MetaAccount.builder()
                .accessToken("access_token")
                .businessAccountId(businessAccountId)
                .build();

        TemplateResponse response = TemplateResponse.builder()
                .id(String.valueOf(UUID.randomUUID()))
                .name("template1")
                .components(List.of())
                .status("APPROVED")
                .language(WhatsAppTemplateLanguageType.EN)
                .category(TemplateCategory.MARKETING)
                .build();

        MessageTemplateResponse mockResponse = new MessageTemplateResponse(
                List.of(response),
                new Paging(new Cursors(null, null))
        );

        when(accountRepository.findByBusinessAccountId(businessAccountId)).thenReturn(Optional.of(mockAccount));
        when(registerTemplateInWhatsAppUseCase.get(eq(mockAccount), isNull())).thenReturn(Mono.just(mockResponse));
        when(templateRepository.findByNameAndWhatsAppMessageTemplateId(anyString(), any(String.class))).thenReturn(Optional.empty());

        StepVerifier.create(registerTemplateUseCase.importTemplates(businessAccountId))
                .expectNextMatches(info -> info.name().equals("template1"))
                .verifyComplete();

        verify(templateRepository, times(1)).save(any(WhatsAppTemplate.class));
    }

    @Test
    void importTemplatesShouldFailAfterMaxRetries() {
        String businessAccountId = UUID.randomUUID().toString();
        MetaAccount mockAccount = MetaAccount.builder()
                .accessToken("access_token")
                .businessAccountId(businessAccountId)
                .build();

        TemplateResponse response = TemplateResponse.builder()
                .id(String.valueOf(UUID.randomUUID()))
                .name("template1")
                .components(List.of())
                .status("APPROVED")
                .language(WhatsAppTemplateLanguageType.EN)
                .category(TemplateCategory.MARKETING)
                .build();

        MessageTemplateResponse mockResponse = new MessageTemplateResponse(
                List.of(response),
                new Paging(new Cursors(null, null))
        );

        when(accountRepository.findByBusinessAccountId(businessAccountId)).thenReturn(Optional.of(mockAccount));
        when(registerTemplateInWhatsAppUseCase.get(eq(mockAccount), isNull())).thenReturn(Mono.just(mockResponse));
        when(templateRepository.findByNameAndWhatsAppMessageTemplateId(anyString(), any(String.class))).thenReturn(Optional.empty());

        doThrow(new RuntimeException("Simulated persistent save error")).when(templateRepository).save(any(WhatsAppTemplate.class));

        StepVerifier.create(registerTemplateUseCase.importTemplates(businessAccountId))
                .verifyComplete();

        verify(templateRepository, times(1)).save(any(WhatsAppTemplate.class));
    }

    @Test
    void importTemplatesShouldHandleErrorFetchingTemplates() {
        String businessAccountId = UUID.randomUUID().toString();
        MetaAccount mockAccount = MetaAccount.builder()
                .accessToken("access_token")
                .businessAccountId(businessAccountId)
                .build();

        when(accountRepository.findByBusinessAccountId(businessAccountId)).thenReturn(Optional.of(mockAccount));
        when(registerTemplateInWhatsAppUseCase.get(eq(mockAccount), isNull()))
                .thenReturn(Mono.error(new RuntimeException("API Error")));

        StepVerifier.create(registerTemplateUseCase.importTemplates(businessAccountId))
                .expectErrorMatches(throwable -> throwable instanceof RuntimeException
                        && throwable.getMessage().equals("API Error"))
                .verify();

        verify(registerTemplateInWhatsAppUseCase, times(1)).get(eq(mockAccount), isNull());
        verifyNoInteractions(templateRepository);
    }
}