package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.pricing.core.model.*;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import com.telxira.smsportal.pricing.core.port.outbound.PricingTierRangeRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DeleteTierRangeUseCaseTest {

    private DeleteTierRangeUseCase deleteUseCase;
    private PricingTierRangeRepository tierRangeRepository;
    private PricingRepository pricingRepository;

    @BeforeEach
    void setUp() {
        tierRangeRepository = Mockito.mock(PricingTierRangeRepository.class);
        pricingRepository = Mockito.mock(PricingRepository.class);
        deleteUseCase = new DeleteTierRangeUseCase(tierRangeRepository, pricingRepository);
    }

    @Test
    void delete_shouldDeleteSuccessfully_whenFuturePricingTierRangeExists() {
        // given
        Long id = 1L;
        PricingTierRange futurePricingTierRange = createPricingTierRange(
                id, "Future Tier", new Country(48),
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(30)
        );

        when(tierRangeRepository.findByIdAndFuture(id)).thenReturn(Optional.of(futurePricingTierRange));
        when(pricingRepository.findByTierRanges(eq(Set.of(id)))).thenReturn(Collections.emptyList());

        // when
        Mono<Void> resultMono = deleteUseCase.delete(id);

        // then
        StepVerifier.create(resultMono)
                .expectComplete()
                .verify();

        verify(tierRangeRepository, times(1)).findByIdAndFuture(id);
        verify(tierRangeRepository, times(1)).delete(id);
    }

    @Test
    void delete_shouldThrowException_whenPricingTierRangeNotFound() {
        // given
        Long id = 1L;

        when(tierRangeRepository.findByIdAndFuture(id)).thenReturn(Optional.empty());

        // when + then
        Assertions.assertThrows(PricingTierRangeException.class, () -> deleteUseCase.delete(id));

        verify(tierRangeRepository, times(1)).findByIdAndFuture(id);
        verify(tierRangeRepository, never()).delete(any());
        verify(pricingRepository, never()).findByTierRanges(any());
    }

    @Test
    void delete_shouldNotCallRepositoryDelete_whenPricingTierRangeIsNull() {
        // given
        Long id = 1L;

        when(tierRangeRepository.findByIdAndFuture(id)).thenReturn(Optional.empty());

        // when & then - exception will be thrown by getFuturePricingTierRange
        Assertions.assertThrows(PricingTierRangeException.class, () -> deleteUseCase.delete(id));

        verify(tierRangeRepository, never()).delete(any());
        verify(pricingRepository, never()).findByTierRanges(any());
    }

    @Test
    void deleteBatch_shouldDeleteSuccessfully_whenValidInputProvided() {
        // given
        Set<Integer> callingCodes = Set.of(48, 380);
        LocalDate validFrom = LocalDate.now().plusDays(1);
        LocalDate validTo = LocalDate.now().plusDays(30);

        List<PricingTierRange> ranges = List.of(
                createPricingTierRange(1L, "Future Tier 1", new Country(48),
                        LocalDate.now().plusDays(2), LocalDate.now().plusDays(30)),
                createPricingTierRange(2L, "Future Tier 2", new Country(380),
                        LocalDate.now().plusDays(3), LocalDate.now().plusDays(30))
        );

        when(tierRangeRepository.findAllByCodesAndValidityBetween(callingCodes, validFrom, validTo))
                .thenReturn(ranges);
        when(pricingRepository.findByTierRanges(eq(Set.of(1L, 2L)))).thenReturn(Collections.emptyList());

        // when
        Mono<Void> resultMono = deleteUseCase.deleteBatch(callingCodes, validFrom, validTo);

        // then
        StepVerifier.create(resultMono)
                .expectComplete()
                .verify();

        verify(tierRangeRepository, times(1)).findAllByCodesAndValidityBetween(callingCodes, validFrom, validTo);
        verify(tierRangeRepository, times(1)).deleteByIds(Set.of(1L, 2L));
    }

    @Test
    void deleteBatch_shouldFilterOutPastRanges_whenRangesIncludePastDates() {
        // given
        Set<Integer> callingCodes = Set.of(48);
        LocalDate validFrom = LocalDate.now().minusDays(30);
        LocalDate validTo = LocalDate.now().plusDays(30);

        List<PricingTierRange> ranges = List.of(
                createPricingTierRange(1L, "Past Tier", new Country(48),
                        LocalDate.now().minusDays(10), LocalDate.now().minusDays(1)),
                createPricingTierRange(2L, "Current Tier", new Country(48),
                        LocalDate.now().minusDays(1), LocalDate.now().plusDays(30)),
                createPricingTierRange(3L, "Future Tier", new Country(48),
                        LocalDate.now().plusDays(1), LocalDate.now().plusDays(30))
        );

        when(tierRangeRepository.findAllByCodesAndValidityBetween(callingCodes, validFrom, validTo))
                .thenReturn(ranges);
        when(pricingRepository.findByTierRanges(eq(Set.of(3L)))).thenReturn(Collections.emptyList());

        // when
        Mono<Void> resultMono = deleteUseCase.deleteBatch(callingCodes, validFrom, validTo);

        // then
        StepVerifier.create(resultMono)
                .expectComplete()
                .verify();

        // Only future tier (id=3) should be deleted
        verify(tierRangeRepository, times(1)).deleteByIds(Set.of(3L));
    }

    @Test
    void deleteBatch_shouldReturnError_whenCallingCodesIsNull() {
        // given
        Set<Integer> callingCodes = null;
        LocalDate validFrom = LocalDate.now().plusDays(1);
        LocalDate validTo = LocalDate.now().plusDays(30);

        // when
        Mono<Void> resultMono = deleteUseCase.deleteBatch(callingCodes, validFrom, validTo);

        // then
        StepVerifier.create(resultMono)
                .expectErrorMatches(throwable ->
                        throwable instanceof PricingTierRangeException &&
                                throwable.getMessage().contains("To delete tier ranges you have provide calling codes and validity range in future")
                )
                .verify();

        verify(tierRangeRepository, never()).findAllByCodesAndValidityBetween(any(), any(), any());
        verify(tierRangeRepository, never()).deleteByIds(any());
    }

    @Test
    void deleteBatch_shouldReturnError_whenCallingCodesIsEmpty() {
        // given
        Set<Integer> callingCodes = Collections.emptySet();
        LocalDate validFrom = LocalDate.now().plusDays(1);
        LocalDate validTo = LocalDate.now().plusDays(30);

        // when
        Mono<Void> resultMono = deleteUseCase.deleteBatch(callingCodes, validFrom, validTo);

        // then
        StepVerifier.create(resultMono)
                .expectErrorMatches(throwable ->
                        throwable instanceof PricingTierRangeException &&
                                throwable.getMessage().contains("To delete tier ranges you have provide calling codes and validity range in future")
                )
                .verify();

        verify(tierRangeRepository, never()).findAllByCodesAndValidityBetween(any(), any(), any());
        verify(tierRangeRepository, never()).deleteByIds(any());
    }

    @Test
    void deleteBatch_shouldReturnError_whenValidFromIsNull() {
        // given
        Set<Integer> callingCodes = Set.of(48, 380);
        LocalDate validFrom = null;
        LocalDate validTo = LocalDate.now().plusDays(30);

        // when
        Mono<Void> resultMono = deleteUseCase.deleteBatch(callingCodes, validFrom, validTo);

        // then
        StepVerifier.create(resultMono)
                .expectErrorMatches(throwable ->
                        throwable instanceof PricingTierRangeException &&
                                throwable.getMessage().contains("To delete tier ranges you have provide calling codes and validity range in future")
                )
                .verify();

        verify(tierRangeRepository, never()).findAllByCodesAndValidityBetween(any(), any(), any());
        verify(tierRangeRepository, never()).deleteByIds(any());
    }

    @Test
    void deleteBatch_shouldCompleteSuccessfully_whenNoRangesFoundToDelete() {
        // given
        Set<Integer> callingCodes = Set.of(48);
        LocalDate validFrom = LocalDate.now().plusDays(1);
        LocalDate validTo = LocalDate.now().plusDays(30);

        when(tierRangeRepository.findAllByCodesAndValidityBetween(callingCodes, validFrom, validTo))
                .thenReturn(Collections.emptyList());
        when(pricingRepository.findByTierRanges(any())).thenReturn(Collections.emptyList());

        // when
        Mono<Void> resultMono = deleteUseCase.deleteBatch(callingCodes, validFrom, validTo);

        // then
        StepVerifier.create(resultMono)
                .expectComplete()
                .verify();

        verify(tierRangeRepository, times(1)).findAllByCodesAndValidityBetween(callingCodes, validFrom, validTo);
        verify(tierRangeRepository, times(1)).deleteByIds(Collections.emptySet());
    }

    @Test
    void deleteBatch_shouldCompleteSuccessfully_whenAllRangesArePast() {
        // given
        Set<Integer> callingCodes = Set.of(48);
        LocalDate validFrom = LocalDate.now().minusDays(30);
        LocalDate validTo = LocalDate.now().plusDays(30);

        List<PricingTierRange> pastRanges = List.of(
                createPricingTierRange(1L, "Past Tier 1", new Country(48),
                        LocalDate.now().minusDays(20), LocalDate.now().minusDays(10)),
                createPricingTierRange(2L, "Past Tier 2", new Country(48),
                        LocalDate.now().minusDays(15), LocalDate.now().minusDays(5))
        );

        when(tierRangeRepository.findAllByCodesAndValidityBetween(callingCodes, validFrom, validTo))
                .thenReturn(pastRanges);
        when(pricingRepository.findByTierRanges(any())).thenReturn(Collections.emptyList());

        // when
        Mono<Void> resultMono = deleteUseCase.deleteBatch(callingCodes, validFrom, validTo);

        // then
        StepVerifier.create(resultMono)
                .expectComplete()
                .verify();

        // No ranges should be deleted since all are in the past
        verify(tierRangeRepository, times(1)).deleteByIds(Collections.emptySet());
    }

    @Test
    void deleteBatch_shouldHandleValidToNull() {
        // given
        Set<Integer> callingCodes = Set.of(48);
        LocalDate validFrom = LocalDate.now().plusDays(1);
        LocalDate validTo = null; // validTo can be null based on the method signature

        List<PricingTierRange> ranges = List.of(
                createPricingTierRange(1L, "Future Tier", new Country(48),
                        LocalDate.now().plusDays(2), null) // no end date
        );

        when(tierRangeRepository.findAllByCodesAndValidityBetween(callingCodes, validFrom, validTo))
                .thenReturn(ranges);
        when(pricingRepository.findByTierRanges(eq(Set.of(1L)))).thenReturn(Collections.emptyList());

        // when
        Mono<Void> resultMono = deleteUseCase.deleteBatch(callingCodes, validFrom, validTo);

        // then
        StepVerifier.create(resultMono)
                .expectComplete()
                .verify();

        verify(tierRangeRepository, times(1)).findAllByCodesAndValidityBetween(callingCodes, validFrom, validTo);
        verify(tierRangeRepository, times(1)).deleteByIds(Set.of(1L));
    }

    @Test
    void delete_shouldThrowWhenPricingBindToRange() {
        Long id = 1L;
        PricingTierRange futurePricingTierRange = createPricingTierRange(
                id, "Future Tier", new Country(48),
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(30)
        );

        when(tierRangeRepository.findByIdAndFuture(id)).thenReturn(Optional.of(futurePricingTierRange));
        when(pricingRepository.findByTierRanges(eq(Set.of(id)))).thenReturn(List.of(new Pricing()));

        //when
        Mono<Void> result = deleteUseCase.delete(id);

        //then
        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof PricingTierRangeException &&
                                throwable.getMessage().contains("Can't remove Pricing Tier Range because there are pricing bind to it")
                )
                .verify();
    }

    @Test
    void deleteBatch_shouldThrowWhenPricingBindToRange() {
        Set<Integer> callingCodes = Set.of(48, 380);
        LocalDate validFrom = LocalDate.now().plusDays(1);
        LocalDate validTo = LocalDate.now().plusDays(30);

        List<PricingTierRange> ranges = List.of(
                createPricingTierRange(1L, "Future Tier 1", new Country(48),
                        LocalDate.now().plusDays(2), LocalDate.now().plusDays(30)),
                createPricingTierRange(2L, "Future Tier 2", new Country(380),
                        LocalDate.now().plusDays(3), LocalDate.now().plusDays(30))
        );


        when(tierRangeRepository.findAllByCodesAndValidityBetween(callingCodes, validFrom, validTo)).thenReturn(ranges);
        when(pricingRepository.findByTierRanges(eq(Set.of(1L, 2L)))).thenReturn(List.of(new Pricing()));

        //when
        Mono<Void> result = deleteUseCase.deleteBatch(callingCodes, validFrom, validTo);

        //then
        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof PricingTierRangeException &&
                                throwable.getMessage().contains("Can't remove Pricing Tier Range because there are pricing bind to it"))
                .verify();
    }

    private PricingTierRange createPricingTierRange(Long id, String name, Country country,
                                                    LocalDate validFrom, LocalDate validTo) {
        PricingTierRange range = new PricingTierRange();
        range.setId(id);
        range.setName(name);
        range.setCountry(country);
        range.setLower(0L);
        range.setUpper(100L);
        range.setUseUpperMax(false);
        range.setCategory(PricingTierCategory.AUTHENTICATION);
        range.setTierType(PricingTierRange.TierType.TIER);
        range.setSchedule(new TiersSchedule(validFrom, validTo));
        return range;
    }
}