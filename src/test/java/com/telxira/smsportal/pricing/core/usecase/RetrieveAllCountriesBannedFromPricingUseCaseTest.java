package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.pricing.core.model.BannedCountry;
import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.RetrieveAllBannedCountriesQuery;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureTestDatabase(replace = NONE)
@Import(MockedRabbitMqConfig.class)
class RetrieveAllCountriesBannedFromPricingUseCaseTest {

    @Autowired
    private RetrieveAllCountriesBannedFromPricingUseCase retrieveAllCountriesBannedFromPricingUseCase;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    @Transactional
    void shouldRetrieveAllCountriesBannedFromPricing() {
        // given
        var businessAccountId = "businessAccountId";
        entityManager.merge(
                BannedCountry.builder()
                        .country(new Country(34))
                        .businessAccountId(businessAccountId)
                        .build());
        entityManager.merge(
                BannedCountry.builder()
                        .country(new Country(218))
                        .businessAccountId(businessAccountId)
                        .build());
        entityManager.merge(
                BannedCountry.builder()
                        .country(new Country(1))
                        .businessAccountId(businessAccountId)
                        .build());

        // and
        var query = new RetrieveAllBannedCountriesQuery(businessAccountId);

        // when
        var results = retrieveAllCountriesBannedFromPricingUseCase.retrieveAllCountriesBannedFromPricing(query);

        // then
        assertThat(results)
                .usingRecursiveComparison()
                .ignoringCollectionOrder()
                .ignoringFields("id", "createdAt", "updatedAt")
                .isEqualTo(List.of(
                        BannedCountry.builder()
                                .country(new Country(1))
                                .businessAccountId(businessAccountId)
                                .build(),
                        BannedCountry.builder()
                                .country(new Country(34))
                                .businessAccountId(businessAccountId)
                                .build(),
                        BannedCountry.builder()
                                .country(new Country(218))
                                .businessAccountId(businessAccountId)
                                .build()));
    }
}
