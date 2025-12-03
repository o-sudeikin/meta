package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.meta.core.model.DictionaryDialCode;
import com.telxira.smsportal.meta.core.require.DictionaryDialCodesRepository;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.PricingTierRangeDto;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.TierRangeStatus;
import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.PricingTierCategory;
import com.telxira.smsportal.pricing.core.model.PricingTierRange;
import com.telxira.smsportal.pricing.core.model.TiersSchedule;
import com.telxira.smsportal.pricing.core.port.outbound.PricingTierRangeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

class RetrievePricingTierRangesUseCaseTest {
    private RetrievePricingTierRangesUseCase useCase;
    private PricingTierRangeRepository rangeRepository;
    private DictionaryDialCodesRepository dialCodesRepository;

    @BeforeEach
    void setUp() {
        rangeRepository = Mockito.mock(PricingTierRangeRepository.class);
        dialCodesRepository = Mockito.mock(DictionaryDialCodesRepository.class);
        useCase = new RetrievePricingTierRangesUseCase(rangeRepository, dialCodesRepository);
    }

    @Test
    void retrievePricingTierRangesTest_shouldRetrieveRanges_forAdmin() {
        // given
        Set<Integer> countryCodes = Set.of(48, 380, 77);
        List<PricingTierRange> expectedRanges = createExpectedRanges();

        Mockito.when(rangeRepository.findAllByCodesAndValidityBetween(eq(countryCodes), any(), any())).thenReturn(expectedRanges);
        Mockito.when(dialCodesRepository.findAlLByDialCodes(Set.of("48", "380", "77")))
                .thenReturn(List.of(
                        new DictionaryDialCode("48", "Poland", "PL"),
                        new DictionaryDialCode("380", "Ukraine", "UA"),
                        new DictionaryDialCode("77", "Kazakhstan", "KZ")
                ));

        // when
        Mono<Map<String, Map<TierRangeStatus, List<PricingTierRangeDto>>>> resultMonoMap =
                useCase.retrievePricingTierRanges(false, countryCodes, null, null);

        // then
        StepVerifier.create(resultMonoMap)
                .expectNextMatches(resultMap -> {
                    // Перевіряємо, чи є всі країни у результаті
                    boolean hasAllCountries = resultMap.containsKey("Poland") &&
                            resultMap.containsKey("Ukraine") &&
                            resultMap.containsKey("Kazakhstan");

                    // Перевіряємо кількість тарифів для кожної країни
                    boolean hasCorrectCounts = resultMap.get("Poland").values().stream().mapToInt(List::size).sum() == 3 &&
                            resultMap.get("Ukraine").values().stream().mapToInt(List::size).sum() == 2 &&
                            resultMap.get("Kazakhstan").values().stream().mapToInt(List::size).sum() == 1;

                    // Перевіряємо наявність статусів тарифів для адміністратора
                    boolean hasStatuses = resultMap.get("Poland").containsKey(TierRangeStatus.ACTIVE) &&
                            resultMap.get("Poland").containsKey(TierRangeStatus.FUTURE);

                    return hasAllCountries && hasCorrectCounts && hasStatuses;
                })
                .expectComplete()
                .verify();
    }

    @Test
    void retrievePricingTierRangesTest_shouldRetrieveRanges_forCustomer() {
        // given
        Set<Integer> countryCodes = Set.of(48, 380, 77);
        List<PricingTierRange> expectedRanges = createExpectedRanges();

        Mockito.when(rangeRepository.findAllByCodesAndValidityBetween(eq(countryCodes), any(), any())).thenReturn(expectedRanges);
        Mockito.when(dialCodesRepository.findAlLByDialCodes(Set.of("48", "380", "77")))
                .thenReturn(List.of(
                        new DictionaryDialCode("48", "Poland", "PL"),
                        new DictionaryDialCode("380", "Ukraine", "UA"),
                        new DictionaryDialCode("77", "Kazakhstan", "KZ")
                ));

        // when
        Mono<Map<String, Map<TierRangeStatus, List<PricingTierRangeDto>>>> resultMonoMap =
                useCase.retrievePricingTierRanges(true, countryCodes, null, null);

        // then
        StepVerifier.create(resultMonoMap)
                .expectNextMatches(resultMap -> {
                    // Перевіряємо, чи є всі країни у результаті
                    boolean hasAllCountries = resultMap.containsKey("Poland") &&
                            resultMap.containsKey("Ukraine") &&
                            resultMap.containsKey("Kazakhstan");

                    // Перевіряємо, що для клієнта відображаються лише активні тарифи
                    boolean onlyActiveStatus = resultMap.get("Poland").size() == 1 &&
                            resultMap.get("Poland").containsKey(TierRangeStatus.ACTIVE);

                    return hasAllCountries && onlyActiveStatus;
                })
                .expectComplete()
                .verify();
    }

    @Test
    void retrievePricingTierRangesTest_shouldRetrieveAllRanges_whenNoCountryCodes() {
        // given
        List<PricingTierRange> expectedRanges = createExpectedRanges();

        Mockito.when(rangeRepository.findAllByCodesAndValidityBetween(any(), any(), any())).thenReturn(expectedRanges);
        Mockito.when(dialCodesRepository.findAll())
                .thenReturn(List.of(
                        new DictionaryDialCode("48", "Poland", "PL"),
                        new DictionaryDialCode("380", "Ukraine", "UA"),
                        new DictionaryDialCode("77", "Kazakhstan", "KZ")
                ));

        // when
        Mono<Map<String, Map<TierRangeStatus, List<PricingTierRangeDto>>>> resultMonoMap =
                useCase.retrievePricingTierRanges(false, null, null, null);

        // then
        StepVerifier.create(resultMonoMap)
                .expectNextMatches(resultMap ->
                        resultMap.containsKey("Poland") &&
                                resultMap.containsKey("Ukraine") &&
                                resultMap.containsKey("Kazakhstan")
                )
                .expectComplete()
                .verify();
    }

    @Test
    void retrievePricingTierRangesTest_shouldHandleUSandCanada() {
        // given
        Set<Integer> countryCodes = Set.of(1);
        List<PricingTierRange> expectedRanges = List.of(
                createPricingTierRange(1L, "US Tier", new Country(1), 0L, 100L,
                        PricingTierCategory.AUTHENTICATION, LocalDate.now().minusDays(1), LocalDate.now().plusDays(30))
        );

        Mockito.when(rangeRepository.findAllByCodesAndValidityBetween(eq(countryCodes), any(), any())).thenReturn(expectedRanges);
        Mockito.when(dialCodesRepository.findAlLByDialCodes(Set.of("1")))
                .thenReturn(List.of(
                        new DictionaryDialCode("1", "United States", "US")
                ));

        // when
        Mono<Map<String, Map<TierRangeStatus, List<PricingTierRangeDto>>>> resultMonoMap =
                useCase.retrievePricingTierRanges(false, countryCodes, null, null);

        // then
        StepVerifier.create(resultMonoMap)
                .expectNextMatches(resultMap ->
                        resultMap.containsKey("USA/Canada") &&
                                resultMap.get("USA/Canada").get(TierRangeStatus.ACTIVE).size() == 1
                )
                .expectComplete()
                .verify();
    }

    @Test
    void retrievePricingTierRangeTest_shouldFilterByDates() {
        // given
        //create date range that should return empty list
        LocalDate fromDate = LocalDate.of(2000, 1, 1);
        LocalDate toDate = LocalDate.of(2001, 1, 1);
        List<PricingTierRange> expectedRanges = createExpectedRanges();

        Mockito.when(rangeRepository.findAll()).thenReturn(expectedRanges);
        Mockito.when(rangeRepository.findAllByCodesAndValidityBetween(eq(null), eq(fromDate), eq(toDate))).thenReturn(Collections.emptyList());
        Mockito.when(dialCodesRepository.findAll())
                .thenReturn(List.of(
                        new DictionaryDialCode("48", "Poland", "PL"),
                        new DictionaryDialCode("380", "Ukraine", "UA"),
                        new DictionaryDialCode("77", "Kazakhstan", "KZ")
                ));

        // when
        Mono<Map<String, Map<TierRangeStatus, List<PricingTierRangeDto>>>> resultMonoMap =
                useCase.retrievePricingTierRanges(false, null, fromDate, toDate);

        // then
        StepVerifier.create(resultMonoMap)
                .expectNextMatches(Map::isEmpty)
                .expectComplete()
                .verify();
    }

    private List<PricingTierRange> createExpectedRanges() {
        return List.of(
                // Poland - 3 ranges (2 active, 1 future)
                createPricingTierRange(1L, "PL Tier 1", new Country(48), 0L, 100L,
                        PricingTierCategory.AUTHENTICATION, LocalDate.now().minusDays(1), LocalDate.now().plusDays(30)),
                createPricingTierRange(2L, "PL Tier 2", new Country(48), 101L, 200L,
                        PricingTierCategory.AUTHENTICATION, LocalDate.now().minusDays(1), LocalDate.now().plusDays(30)),
                createPricingTierRange(3L, "PL Future Tier", new Country(48), 0L, 100L,
                        PricingTierCategory.AUTHENTICATION, LocalDate.now().plusDays(10), LocalDate.now().plusDays(40)),

                // Ukraine - 2 ranges (1 active, 1 past)
                createPricingTierRange(4L, "UA Tier 1", new Country(380), 0L, 100L,
                        PricingTierCategory.AUTHENTICATION, LocalDate.now().minusDays(1), LocalDate.now().plusDays(30)),
                createPricingTierRange(5L, "UA Past Tier", new Country(380), 0L, 100L,
                        PricingTierCategory.AUTHENTICATION, LocalDate.now().minusDays(30), LocalDate.now().minusDays(1)),

                // Kazakhstan - 1 range (active)
                createPricingTierRange(6L, "KZ Tier 1", new Country(77), 0L, 100L,
                        PricingTierCategory.AUTHENTICATION, LocalDate.now().minusDays(1), LocalDate.now().plusDays(30))
        );
    }

    private PricingTierRange createPricingTierRange(Long id, String name, Country country,
                                                    Long lower, Long upper, PricingTierCategory category,
                                                    LocalDate validFrom, LocalDate validTo) {
        PricingTierRange range = new PricingTierRange();
        range.setId(id);
        range.setName(name);
        range.setCountry(country);
        range.setLower(lower);
        range.setUpper(upper);
        range.setUseUpperMax(upper == null);
        range.setCategory(category);
        range.setTierType(PricingTierRange.TierType.defineTierType(lower));
        range.setSchedule(new TiersSchedule(validFrom, validTo));
        return range;
    }

}