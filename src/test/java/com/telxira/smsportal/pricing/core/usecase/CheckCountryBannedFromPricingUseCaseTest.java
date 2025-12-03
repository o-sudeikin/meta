package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.pricing.core.model.BannedCountry;
import com.telxira.smsportal.pricing.core.model.CheckCountryBannedFromPricingQuery;
import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.UnbanPricingForCountryCommand;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureTestDatabase(replace = NONE)
@Import(MockedRabbitMqConfig.class)
class CheckCountryBannedFromPricingUseCaseTest {

    @Autowired
    private CheckCountryBannedFromPricingUseCase checkCountryBannedFromPricingUseCase;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    @Transactional
    void shouldRecognizeCountryAsBannedIfBanned() {
        // given
        var country = new Country(34);
        var businessAccountId = "businessAccountId";

        // and
        entityManager.merge(
                BannedCountry.builder()
                        .country(country)
                        .businessAccountId(businessAccountId)
                        .build());

        // and
        var cmd = new CheckCountryBannedFromPricingQuery(country, businessAccountId);

        // when
        var result = checkCountryBannedFromPricingUseCase.isCountryBannedFromPricing(cmd);

        // then
        assertThat(result).isTrue();
    }

    @Test
    @Transactional
    void shouldNotRecognizeCountryAsBannedIfNotBanned() {
        // given
        var country = new Country(34);
        var businessAccountId = "businessAccountId";
        var cmd = new CheckCountryBannedFromPricingQuery(country, businessAccountId);

        // when
        var result = checkCountryBannedFromPricingUseCase.isCountryBannedFromPricing(cmd);

        // then
        assertThat(result).isFalse();
    }
}
