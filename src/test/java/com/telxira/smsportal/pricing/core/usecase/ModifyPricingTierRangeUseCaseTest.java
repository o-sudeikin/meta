package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.PricingTierRangeDto;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.TierRangeStatus;
import com.telxira.smsportal.pricing.core.model.*;
import com.telxira.smsportal.pricing.core.port.outbound.PricingTierRangeRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;

class ModifyPricingTierRangeUseCaseTest {
    private ModifyPricingTierRangeUseCase modifyPricingTierRangeUseCase;
    private PricingTierRangeRepository tierRangeRepository;

    @BeforeEach
    void setUp() {
        tierRangeRepository = Mockito.mock(PricingTierRangeRepository.class);
        modifyPricingTierRangeUseCase = new ModifyPricingTierRangeUseCase(tierRangeRepository);
    }

    @Test
    void updateTest_shouldUpdateSuccessfully() {
        // given
        Long id = 123L;

        List<PricingTierRangeDto> list = new ArrayList<>();
        PricingTierRangeDto existingRangeDto = new PricingTierRangeDto(
                123L,
                48,
                "Tier 1",
                0L,
                100L,
                false,
                PricingTierCategory.AUTHENTICATION,
                null,
                new TiersSchedule(LocalDate.of(2025, 10, 1), null));
        list.add(existingRangeDto);
        Country country = new Country(48);
        PricingTierRange existingRange = new PricingTierRange(
                id, "Tier 1", country, 0L, 100L,
                false, PricingTierCategory.AUTHENTICATION,
                PricingTierRange.TierType.LIST,
                new TiersSchedule(LocalDate.of(2025, 10, 1), null)
        );

        PricingTierRange updatedRange = new PricingTierRange(
                id, "Tier 1", country, 0L, 100L,
                false, PricingTierCategory.AUTHENTICATION,
                PricingTierRange.TierType.TIER,
                new TiersSchedule(LocalDate.of(2025, 10, 1),
                        LocalDate.of(2026, 11, 1))
        );

        Mockito.when(tierRangeRepository.findAllByIdIn(List.of(id))).thenReturn(List.of(existingRange));
        Mockito.when(tierRangeRepository.findAllByCodesAndValidity(Set.of(48), LocalDate.of(2025, 10, 1), null))
                        .thenReturn(List.of(existingRange));
        Mockito.when(tierRangeRepository.findAllInterferedByCountriesAndDate(Set.of(country), LocalDate.of(2026, 11, 1)))
                        .thenReturn(List.of(existingRange));
        Mockito.when(tierRangeRepository.save(any())).thenReturn(updatedRange);
        Mockito.doNothing().when(tierRangeRepository).deleteByIds(any());

        // when
        Mono<PricingTierRangeDto> resultMono = modifyPricingTierRangeUseCase.update(list);

        // then
        StepVerifier.create(resultMono)
                .expectComplete();

        Mockito.verify(tierRangeRepository, Mockito.atMostOnce()).save(any());
        Mockito.verify(tierRangeRepository, Mockito.atMostOnce()).deleteByIds(any());
    }

    @Test
    void updateTest_shouldThrowException_whenNoRangesToUpdate() {
        // given
        Long id = 123L;

        List<PricingTierRangeDto> list = new ArrayList<>();
        PricingTierRangeDto existingRangeDto = new PricingTierRangeDto(
                123L,
                48,
                "Tier 1",
                0L,
                100L,
                false,
                PricingTierCategory.AUTHENTICATION,
                null,
                new TiersSchedule(LocalDate.of(2025, 10, 1), null));
        list.add(existingRangeDto);

        Mockito.when(tierRangeRepository.findAllByIdIn(List.of(id))).thenReturn(List.of());

        //when
        Mono<PricingTierRangeDto> mono = modifyPricingTierRangeUseCase.update(list);

        //then
        StepVerifier.create(mono)
                .expectErrorMatches(throwable -> throwable instanceof EntityNotFoundException)
                .verify();
    }

    @Test
    void updateTest_shouldThrowException_whenOverlappingRangesFound() {
        // given
        List<PricingTierRangeDto> list = new ArrayList<>();
        PricingTierRangeDto rangeToUpdate = new PricingTierRangeDto(
                1L,
                48,
                "Tier 1",
                0L,
                100L,
                false,
                PricingTierCategory.AUTHENTICATION,
                null,
                new TiersSchedule(LocalDate.of(2025, 9, 10), null));
        list.add(rangeToUpdate);
        Country country = new Country(48);

        PricingTierRange existingToBeUpdated = new PricingTierRange(
                1L, "Tier 1", country, 1L, 20L, false, PricingTierCategory.AUTHENTICATION, null,
                new TiersSchedule(LocalDate.of(2025, 10, 1), null)
        );
        PricingTierRange existing = new PricingTierRange(
                2L, "Tier 1", country, 0L, 100L, false, PricingTierCategory.AUTHENTICATION, null,
                new TiersSchedule(LocalDate.of(2025, 9, 1),
                        LocalDate.of(2025, 9, 30))
        );

        Mockito.when(tierRangeRepository.findAllByIdIn(List.of(1L))).thenReturn(List.of(existingToBeUpdated));
        Mockito.when(tierRangeRepository.findAllByCodesAndValidity(any(), any(), any())).thenReturn(new ArrayList<>(List.of(existingToBeUpdated)));
        Mockito.when(tierRangeRepository.findAllInterferedByCountriesAndDate(any(), any())).thenReturn(new ArrayList<>(List.of(existingToBeUpdated, existing)));

        //when
        Mono<PricingTierRangeDto> result = modifyPricingTierRangeUseCase.update(list);

        //then
        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof PricingTierRangeException
                && throwable.getMessage().contains("Price tier ranges overlap"))
                .verify();

        Mockito.verify(tierRangeRepository, Mockito.never()).save(any());
        Mockito.verify(tierRangeRepository, Mockito.never()).deleteByIds(any());
    }

    @Test
    void updateTest_shouldThrowEntityNotFoundException() {
        // given
        Long id = 123L;
        List<PricingTierRangeDto> list = new ArrayList<>();
        PricingTierRangeDto existingRangeDto = new PricingTierRangeDto(
                1L,
                380,
                "Tier 1",
                0L,
                100L,
                false,
                PricingTierCategory.AUTHENTICATION,
                TierRangeStatus.ACTIVE,
                new TiersSchedule(LocalDate.of(2025, 10, 1), null));
        list.add(existingRangeDto);

        Mockito.when(tierRangeRepository.findActiveById(id)).thenReturn(Optional.empty());

        // when
        Mono<PricingTierRangeDto> resultMono = modifyPricingTierRangeUseCase.update(list);

        // then
        StepVerifier.create(resultMono)
                .expectErrorMatches(throwable -> throwable instanceof EntityNotFoundException)
                .verify();
    }

}