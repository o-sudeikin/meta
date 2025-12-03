package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.core.model.MetaTenant;
import com.telxira.smsportal.meta.outbound.persistence.MetaAccountEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaTenantEntityRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.auditing.AuditingHandler;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@DirtiesContext
@SpringBootTest
@AutoConfigureWebTestClient
@AutoConfigureTestDatabase(replace = NONE)
@Import(MockedRabbitMqConfig.class)
public class MetaTenantCrudTest {

    @Autowired
    private WebTestClient webClient;

    @Autowired
    private MetaTenantEntityRepository tenantRepository;

    @Autowired
    private MetaAccountEntityRepository accountRepository;

    @MockBean
    private DateTimeProvider dateTimeProvider;

    @SpyBean
    private AuditingHandler handler;

    @BeforeEach
    void setUp() {
        handler.setDateTimeProvider(dateTimeProvider);
    }

    @AfterEach
    void tearDown() {
        accountRepository.deleteAll();
        tenantRepository.deleteAll();
    }

    @Test
    @WithMockUser
    public void shouldCreateWhatsAppTenant() {
        // given
        Instant createdDateTime = LocalDateTime.of(2023, 10, 1, 12, 0, 0).toInstant(ZoneOffset.UTC);
        when(dateTimeProvider.getNow()).thenReturn(Optional.of(createdDateTime));

        // when
        this.webClient
                .post().uri("/api/tenants")
                .contentType(APPLICATION_JSON)
                .bodyValue("""
                            {
                                "customerUuid": "00000001-0001-0001-0001-000000000001"
                            }
                        """)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody()
                .json(String.format("""
                        {
                            "customerUuid": "00000001-0001-0001-0001-000000000001",
                            "createdAt": "%s",
                            "updatedAt": "%s"
                        }
                        """, createdDateTime, createdDateTime), true);

        List<MetaTenant> tenants = tenantRepository.findAll();
        assertEquals(1, tenants.size());
        MetaTenant tenant = tenants.get(0);
        assertEquals(UUID.fromString("00000001-0001-0001-0001-000000000001"), tenant.getExternalId());
    }

    @Test
    @WithMockUser
    public void shouldFindWhatsAppTenant() {
        // given
        Instant createdDateTime = LocalDateTime.of(2023, 10, 1, 12, 0, 0).toInstant(ZoneOffset.UTC);
        when(dateTimeProvider.getNow()).thenReturn(Optional.of(createdDateTime));
        createTenant();

        // when
        this.webClient
                .get().uri("/api/tenants/00000001-0001-0001-0001-000000000001")
                .exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody()
                .json(String.format("""
                        {
                            "customerUuid": "00000001-0001-0001-0001-000000000001",
                            "createdAt": "%s",
                            "updatedAt": "%s"
                        }
                        """, createdDateTime, createdDateTime), true);
    }

    @Test
    @WithMockUser
    public void shouldDeleteWhatsAppTenant() {
        //given
        Instant createdDateTime = LocalDateTime.of(2023, 10, 1, 12, 0, 0).toInstant(ZoneOffset.UTC);
        when(dateTimeProvider.getNow()).thenReturn(Optional.of(createdDateTime));
        createTenant();

        // when
        this.webClient
                .delete()
                .uri("/api/tenants/00000001-0001-0001-0001-000000000001")
                .exchange()
                // then
                .expectStatus().isNoContent();

        assertEquals(0, tenantRepository.findAll().size());
    }

    private void createTenant() {
        tenantRepository.save(
                new MetaTenant().setExternalId(UUID.fromString("00000001-0001-0001-0001-000000000001"))
        );
    }
}
