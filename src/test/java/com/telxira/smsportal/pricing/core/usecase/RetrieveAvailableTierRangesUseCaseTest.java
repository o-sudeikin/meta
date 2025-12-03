package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.TierRangeStatus;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.TierRangeSummaryInfo;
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
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

class RetrieveAvailableTierRangesUseCaseTest {
    private PricingTierRangeRepository repository;

    private RetrieveAvailableTierRangesUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(PricingTierRangeRepository.class);
        useCase = new RetrieveAvailableTierRangesUseCase(repository);
    }

    @Test
    void retrieveAvailableTierRangesTest_shouldReturnFuture() {
        //given
        Set<Country> countries = Set.of(new Country(48), new Country(380));

        LocalDate futureFrom = LocalDateTime.now().plusDays(10).toLocalDate();
        LocalDate futureTo = LocalDateTime.now().plusDays(20).toLocalDate();
        TiersSchedule futureSchedule = new TiersSchedule(futureFrom, futureTo);
        List<PricingTierRange> existingRanges = List.of(
                new PricingTierRange(1L, "Base", new Country(48), 0L, 100L, false, PricingTierCategory.UTILITY, PricingTierRange.TierType.LIST,
                        futureSchedule),
                new PricingTierRange(2L, "Tier 1", new Country(48), 101L, 1000L, false, PricingTierCategory.UTILITY, PricingTierRange.TierType.TIER,
                        futureSchedule),
                new PricingTierRange(3L, "Base", new Country(380), 0L, 100L, false, PricingTierCategory.UTILITY, PricingTierRange.TierType.LIST,
                        futureSchedule),
                new PricingTierRange(4L, "Tier 1", new Country(380), 101L, 10000L, false, PricingTierCategory.UTILITY, PricingTierRange.TierType.LIST,
                        futureSchedule)
        );
        Mockito.when(repository.findAllByCountriesAvailable(Mockito.eq(countries), Mockito.eq(LocalDate.now())))
                .thenReturn(existingRanges);

        //when
        Mono<TierRangeSummaryInfo> resultMono = useCase.retrieveAvailableTierRanges(List.of(48, 380));

        //then
        StepVerifier.create(resultMono)
                .expectNextMatches(tierRangeSummaryInfo ->
                        tierRangeSummaryInfo.countries().size() == 2
                                && tierRangeSummaryInfo.countries().get(48).size() == 1
                                && tierRangeSummaryInfo.countries().get(380).size() == 1
                                && tierRangeSummaryInfo.countries().get(380).stream().allMatch(element -> TierRangeStatus.FUTURE.equals(element.status()))
                                && tierRangeSummaryInfo.countries().get(48).stream().allMatch(element -> TierRangeStatus.FUTURE.equals(element.status())))
                .expectComplete()
                .verify();
    }

    @Test
    void retrieveAvailableTierRangesTest_shouldReturnFutureAndCurrent() {
        //given
        Set<Country> countries = Set.of(new Country(48), new Country(380));
        LocalDate nowFrom = LocalDateTime.now().minusDays(2).toLocalDate();
        LocalDate nowTo = LocalDateTime.now().plusDays(2).toLocalDate();
        TiersSchedule nowSchedule = new TiersSchedule(nowFrom, nowTo);

        LocalDate futureFrom = LocalDateTime.now().plusDays(10).toLocalDate();
        LocalDate futureTo = LocalDateTime.now().plusDays(20).toLocalDate();
        TiersSchedule futureSchedule = new TiersSchedule(futureFrom, futureTo);
        List<PricingTierRange> existingRanges = List.of(
                new PricingTierRange(1L, "Base", new Country(48), 0L, 100L, false, PricingTierCategory.UTILITY, PricingTierRange.TierType.LIST,
                        futureSchedule),
                new PricingTierRange(2L, "Tier 1", new Country(48), 101L, 1000L, false, PricingTierCategory.UTILITY, PricingTierRange.TierType.TIER,
                        futureSchedule),
                new PricingTierRange(3L, "Base", new Country(380), 0L, 100L, false, PricingTierCategory.UTILITY, PricingTierRange.TierType.LIST,
                        futureSchedule),
                new PricingTierRange(4L, "Tier 1", new Country(380), 101L, 10000L, false, PricingTierCategory.UTILITY, PricingTierRange.TierType.LIST,
                        futureSchedule),
                new PricingTierRange(5L, "Base", new Country(48), 0L, 100L, false, PricingTierCategory.UTILITY, PricingTierRange.TierType.LIST,
                        nowSchedule),
                new PricingTierRange(6L, "Tier 1", new Country(48), 101L, 1000L, false, PricingTierCategory.UTILITY, PricingTierRange.TierType.TIER,
                        nowSchedule),
                new PricingTierRange(7L, "Base", new Country(380), 0L, 100L, false, PricingTierCategory.UTILITY, PricingTierRange.TierType.LIST,
                        nowSchedule),
                new PricingTierRange(8L, "Tier 1", new Country(380), 101L, 10000L, false, PricingTierCategory.UTILITY, PricingTierRange.TierType.LIST,
                        nowSchedule)
        );
        Mockito.when(repository.findAllByCountriesAvailable(Mockito.eq(countries), Mockito.eq(LocalDate.now())))
                .thenReturn(existingRanges);

        //when
        Mono<TierRangeSummaryInfo> resultMono = useCase.retrieveAvailableTierRanges(List.of(48, 380));

        //then
        //it should return 1 active and 1 future for 380 and 48 countries
        StepVerifier.create(resultMono)
                .expectNextMatches(tierRangeSummaryInfo ->
                        tierRangeSummaryInfo.countries().size() == 2
                                && tierRangeSummaryInfo.countries().get(48).size() == 2
                                && tierRangeSummaryInfo.countries().get(380).size() == 2
                                && tierRangeSummaryInfo.countries().get(48).stream().filter(element -> TierRangeStatus.FUTURE.equals(element.status())).count() == 1
                                && tierRangeSummaryInfo.countries().get(48).stream().filter(element -> TierRangeStatus.ACTIVE.equals(element.status())).count() == 1
                                && tierRangeSummaryInfo.countries().get(380).stream().filter(element -> TierRangeStatus.FUTURE.equals(element.status())).count() == 1
                                && tierRangeSummaryInfo.countries().get(380).stream().filter(element -> TierRangeStatus.ACTIVE.equals(element.status())).count() == 1)
                .expectComplete()
                .verify();
    }

}