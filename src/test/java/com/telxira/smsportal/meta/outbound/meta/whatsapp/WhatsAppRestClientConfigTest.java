package com.telxira.smsportal.meta.outbound.meta.whatsapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RequestInterceptorTest {

    private RequestInterceptor rqInterceptor;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        rqInterceptor = new WhatsAppRestClientConfig(objectMapper).rqInterceptor();
    }

    @Test
    void shouldAddLocaleParamIfNotPresent() {
        // Given
        RequestTemplate requestTemplate = new RequestTemplate();
        requestTemplate.method("GET");
        requestTemplate.append("/test");

        // When
        rqInterceptor.apply(requestTemplate);

        // Then
        assertTrue(requestTemplate.queries().containsKey("locale"));
        assertEquals("en_US", requestTemplate.queries().get("locale").iterator().next());
    }

    @Test
    void shouldNotAddLocaleParamIfAlreadyPresent() {
        // Given
        RequestTemplate requestTemplate = new RequestTemplate();
        requestTemplate.method("GET");
        requestTemplate.append("/test");
        requestTemplate.query("locale", "en_US");

        // When
        rqInterceptor.apply(requestTemplate);

        // Then
        assertTrue(requestTemplate.queries().containsKey("locale"));
        assertEquals("en_US", requestTemplate.queries().get("locale").iterator().next());
    }

    @Test
    void shouldConfirmThatLocalIsEnglish() {
        // Given
        RequestTemplate requestTemplate = new RequestTemplate();
        requestTemplate.method("GET");
        requestTemplate.append("/test");
        requestTemplate.query("locale", "fr_FR");

        // When
        rqInterceptor.apply(requestTemplate);

        // Then
        assertTrue(requestTemplate.queries().containsKey("locale"));
        assertNotEquals("en_US", requestTemplate.queries().get("locale").iterator().next());
    }
}