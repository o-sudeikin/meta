package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.MockedAuditingEntityListenerConfig;
import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.outbound.persistence.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@WithMockUser
@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureTestDatabase(replace = NONE)
@AutoConfigureWebTestClient
@Import({
        MockedRabbitMqConfig.class,
        MockedAuditingEntityListenerConfig.class
})
@DirtiesContext
@Sql(value = "/scripts/CdrControllerTest.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(value = "/scripts/CdrControllerCleanUp.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class CdrControllerTest {

    private static final String URI = "/api/cdr/{tenantId}";

    @Autowired
    private WebTestClient webClient;

    @Autowired
    private MetaTargetEntityRepository targetRepository;

    @Autowired
    private MetaMessageEntityRepository messageRepository;

    @Autowired
    private MetaAccountEntityRepository accountRepository;

    @Autowired
    private MetaTenantEntityRepository tenantRepository;

    @Autowired
    private MetaPhoneNumberEntityRepository phoneNumberRepository;

    @Autowired
    private WhatsappPriceListMonthlyFeeEntityRepository monthlyFeeRepository;
    @Autowired
    private MetaPhoneNumberEntityRepository metaPhoneNumberEntityRepository;

    @AfterEach
    void cleanRepositories() {
        messageRepository.deleteAll();
        targetRepository.deleteAll();
        metaPhoneNumberEntityRepository.deleteAll();
        accountRepository.deleteAll();
        tenantRepository.deleteAll();
        monthlyFeeRepository.deleteAll();
    }

    @Test
    void crdForNotExistingTenantIdShouldBeEmpty() {
        webClient.get().uri(URI + "?size=10", "116fd5d5-8695-460d-92c1-8e5f6590f222")
                .exchange()
                .expectStatus().isOk()
                .expectBody().json("""
                        {
                           "content":[],
                           "pageable":{
                              "pageNumber":0,
                              "pageSize":10,
                              "sort":{
                                 "empty":true,
                                 "sorted":false,
                                 "unsorted":true
                              },
                              "offset":0,
                              "paged":true,
                              "unpaged":false
                           },
                           "size":10,
                           "number":0,
                           "sort":{
                              "empty":true,
                              "sorted":false,
                              "unsorted":true
                           },
                           "first":true,
                           "last":true,
                           "numberOfElements":0,
                           "empty":true
                        }""", true);
    }

    @Test
    void crdForExistingTenantIdShouldBeReturned() {
        webClient.get().uri(URI, "cc6fd5d5-8695-460d-92c1-8e5f6590f8fb")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content[0].receiver").isEqualTo("TEST ACCOUNT")
                .jsonPath("$.content[0].sender").isEqualTo("+48123456701")
                .jsonPath("$.content[0].destinationName").isEqualTo("Poland")
                .jsonPath("$.content[0].lastStatus").isEqualTo("DELIVERED")
                .jsonPath("$.content[0].account").isEqualTo("295908630264329")
                .jsonPath("$.content[0].createDateTime").isNotEmpty()
                .jsonPath("$.content[0].lastStatusTime").isNotEmpty()
                .jsonPath("$.content[1].receiver").isEqualTo("+48123456701")
                .jsonPath("$.content[1].sender").isEqualTo("TEST ACCOUNT")
                .jsonPath("$.content[1].destinationName").isEqualTo("Poland")
                .jsonPath("$.content[1].lastStatus").isEqualTo("READ")
                .jsonPath("$.content[1].account").isEqualTo("295908630264329")
                .jsonPath("$.content[1].createDateTime").isNotEmpty()
                .jsonPath("$.content[1].lastStatusTime").isNotEmpty()
                .jsonPath("$.pageable.pageNumber").isEqualTo(0)
                .jsonPath("$.pageable.pageSize").isEqualTo(20)
                .jsonPath("$.pageable.sort.empty").isEqualTo(true)
                .jsonPath("$.pageable.sort.sorted").isEqualTo(false)
                .jsonPath("$.pageable.sort.unsorted").isEqualTo(true)
                .jsonPath("$.pageable.offset").isEqualTo(0)
                .jsonPath("$.pageable.paged").isEqualTo(true)
                .jsonPath("$.pageable.unpaged").isEqualTo(false)
                .jsonPath("$.size").isEqualTo(20)
                .jsonPath("$.number").isEqualTo(0)
                .jsonPath("$.sort.empty").isEqualTo(true)
                .jsonPath("$.sort.sorted").isEqualTo(false)
                .jsonPath("$.sort.unsorted").isEqualTo(true)
                .jsonPath("$.first").isEqualTo(true)
                .jsonPath("$.last").isEqualTo(true)
                .jsonPath("$.numberOfElements").isEqualTo(11)
                .jsonPath("$.empty").isEqualTo(false);
    }

    @Test
    void crdCanBeSortedByStatusDetailsDesc() {
        webClient.get().uri(URI + "?sort=statusDetails,desc", "cc6fd5d5-8695-460d-92c1-8e5f6590f8fb")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content[0].statusDetails").isEqualTo("Message failed to send because more than 24 hours have passed since the customer last replied to this number.");
    }

    @Test
    void crdCanBeFilteredStatusDetails() {
        webClient.get().uri(URI + "?statusDetails=failed", "cc6fd5d5-8695-460d-92c1-8e5f6590f8fb")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content[0].statusDetails").isEqualTo("Message failed to send because more than 24 hours have passed since the customer last replied to this number.")
                .jsonPath("$.numberOfElements").isEqualTo(1);
    }

    @Test
    void crdCanBeFilteredByReceiver() {
        webClient.get().uri(URI + "?receiver=test", "cc6fd5d5-8695-460d-92c1-8e5f6590f8fb")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content[0].receiver").isEqualTo("TEST ACCOUNT")
                .jsonPath("$.content[1].receiver").isEqualTo("TEST ACCOUNT")
                .jsonPath("$.content[2].receiver").isEqualTo("TEST ACCOUNT")
                .jsonPath("$.content[3].receiver").isEqualTo("TEST ACCOUNT")
                .jsonPath("$.content[4].receiver").isEqualTo("TEST ACCOUNT")
                .jsonPath("$.content[5].receiver").isEqualTo("TEST ACCOUNT")
                .jsonPath("$.content[6].receiver").isEqualTo("TEST ACCOUNT")
                .jsonPath("$.numberOfElements").isEqualTo(7);
    }

    @Test
    void crdCanBeFilteredBySender() {
        webClient.get().uri(URI + "?sender=test", "cc6fd5d5-8695-460d-92c1-8e5f6590f8fb")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content[0].sender").isEqualTo("TEST ACCOUNT")
                .jsonPath("$.content[1].sender").isEqualTo("TEST ACCOUNT")
                .jsonPath("$.content[2].sender").isEqualTo("TEST ACCOUNT")
                .jsonPath("$.content[3].sender").isEqualTo("TEST ACCOUNT")
                .jsonPath("$.numberOfElements").isEqualTo(4);
    }
}
