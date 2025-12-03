package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.meta.core.model.DictionaryDialCode;
import com.telxira.smsportal.meta.core.require.DictionaryDialCodesRepository;
import com.telxira.smsportal.pricing.adapter.inbound.rest.SetupPricingTierRangeRequest;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.PricingTierRangeDto;
import com.telxira.smsportal.pricing.core.model.*;
import com.telxira.smsportal.pricing.core.port.outbound.PricingTierRangeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.util.*;

class SetupPricingTierRangeUseCaseTest {
    private SetupPricingTierRangeUseCase setupPricingTierRangeUseCase;

    private DictionaryDialCodesRepository dialCodesRepository;
    private PricingTierRangeRepository tierRangeRepository;
    private PricingTierRangeConflictDetectionUseCase conflictDetectionUseCase;

    @BeforeEach
    void setUp() {
        dialCodesRepository = Mockito.mock(DictionaryDialCodesRepository.class);
        tierRangeRepository = Mockito.mock(PricingTierRangeRepository.class);
        conflictDetectionUseCase = Mockito.mock(PricingTierRangeConflictDetectionUseCase.class);
        setupPricingTierRangeUseCase = new SetupPricingTierRangeUseCase(dialCodesRepository, tierRangeRepository, conflictDetectionUseCase);
    }

    @Test
    void setupTest_shouldSetupWhenNoRanges() {
        // given
        Map<PricingTierCategory, List<SetupPricingTierRangeRequest.TierRangeData>> tierRangeData = new HashMap<>();
        List<SetupPricingTierRangeRequest.TierRangeData> tierDataList = List.of(
                new SetupPricingTierRangeRequest.TierRangeData("Tier 1", 0L, 100L, false)
        );
        tierRangeData.put(PricingTierCategory.AUTHENTICATION, tierDataList);

        TiersSchedule schedule = new TiersSchedule(LocalDate.of(2025, 8, 3), LocalDate.of(2025, 8, 5));
        SetupPricingTierRangeRequest request = new SetupPricingTierRangeRequest(
                List.of(new Country(48)),
                tierRangeData,
                schedule
        );

        DictionaryDialCode expectedDialCode = new DictionaryDialCode("48", "Poland", "PL");
        List<DictionaryDialCode> dialCodes = List.of(expectedDialCode);

        PricingTierRange expectedSaved = new PricingTierRange();
        expectedSaved.setId(1L);
        expectedSaved.setName("Tier 1");
        expectedSaved.setCountry(new Country(48));
        expectedSaved.setLower(0L);
        expectedSaved.setUpper(100L);
        expectedSaved.setUseUpperMax(false);
        expectedSaved.setCategory(PricingTierCategory.AUTHENTICATION);
        expectedSaved.setTierType(PricingTierRange.TierType.LIST);
        expectedSaved.setSchedule(schedule);

        Mockito.when(dialCodesRepository.findAlLByDialCodes(Set.of("48"))).thenReturn(dialCodes);
        Mockito.when(tierRangeRepository.saveAll(Mockito.anyList())).thenReturn(List.of(expectedSaved));
        Mockito.when(tierRangeRepository.findAllByCountriesAndCategories(Set.of(new Country(48)), Set.of(PricingTierCategory.AUTHENTICATION)))
                .thenReturn(Collections.emptyList());
        Mockito.when(conflictDetectionUseCase.checkForConflictOnCreation(Mockito.anyMap(), Mockito.anyList(), Mockito.any())).thenReturn(false);

        // when
        Mono<List<PricingTierRangeDto>> resultMono = setupPricingTierRangeUseCase.setup(request);

        // then
        StepVerifier.create(resultMono)
                .expectNextMatches(dtoList -> {
                    if (dtoList.size() != 1) return false;
                    PricingTierRangeDto dto = dtoList.get(0);
                    return dto.callingCode() == 48 &&
                            dto.lower() == 0L &&
                            dto.upper() == 100L &&
                            dto.category().equals(PricingTierCategory.AUTHENTICATION);
                })
                .verifyComplete();
    }

    @Test
    void setupTest_shouldSetupWithoutDuplicatesForCountriesWithPrefixPlusOne() {
        // given
        Map<PricingTierCategory, List<SetupPricingTierRangeRequest.TierRangeData>> tierRangeData = new HashMap<>();
        List<SetupPricingTierRangeRequest.TierRangeData> tierDataList = List.of(
                new SetupPricingTierRangeRequest.TierRangeData("Tier 1", 0L, 100L, false)
        );
        tierRangeData.put(PricingTierCategory.AUTHENTICATION, tierDataList);

        TiersSchedule schedule = new TiersSchedule(LocalDate.of(2025, 8, 3), LocalDate.of(2025, 8, 5));
        SetupPricingTierRangeRequest request = new SetupPricingTierRangeRequest(
                List.of(new Country(1)),
                tierRangeData,
                schedule
        );

        List<DictionaryDialCode> dialCodes = List.of(
                new DictionaryDialCode("1", "Canada", "PL"),
                new DictionaryDialCode("1", "USA", "US"));

        PricingTierRange expectedSaved = new PricingTierRange();
        expectedSaved.setId(1L);
        expectedSaved.setName("Tier 1");
        expectedSaved.setCountry(new Country(1));
        expectedSaved.setLower(0L);
        expectedSaved.setUpper(100L);
        expectedSaved.setUseUpperMax(false);
        expectedSaved.setCategory(PricingTierCategory.AUTHENTICATION);
        expectedSaved.setTierType(PricingTierRange.TierType.LIST);
        expectedSaved.setSchedule(schedule);

        Mockito.when(dialCodesRepository.findAlLByDialCodes(Set.of("1"))).thenReturn(dialCodes);
        Mockito.when(tierRangeRepository.saveAll(Mockito.anyList())).thenReturn(List.of(expectedSaved));
        Mockito.when(tierRangeRepository.findAllByCountriesAndCategories(Set.of(new Country(48)), Set.of(PricingTierCategory.AUTHENTICATION)))
                .thenReturn(Collections.emptyList());
        Mockito.when(conflictDetectionUseCase.checkForConflictOnCreation(Mockito.anyMap(), Mockito.anyList(), Mockito.any())).thenReturn(false);

        // when
        Mono<List<PricingTierRangeDto>> resultMono = setupPricingTierRangeUseCase.setup(request);

        // then
        StepVerifier.create(resultMono)
                .expectNextMatches(dtoList -> {
                    if (dtoList.size() != 1) return false;
                    PricingTierRangeDto dto = dtoList.get(0);
                    return dto.callingCode() == 1 &&
                            dto.lower() == 0L &&
                            dto.upper() == 100L &&
                            dto.category().equals(PricingTierCategory.AUTHENTICATION);
                })
                .verifyComplete();
    }

    @Test
    void setupTest_shouldThrowCountryNotFoundException() {
        // given
        Map<PricingTierCategory, List<SetupPricingTierRangeRequest.TierRangeData>> tierRangeData = new HashMap<>();
        List<SetupPricingTierRangeRequest.TierRangeData> tierDataList = List.of(
                new SetupPricingTierRangeRequest.TierRangeData("Tier 1", 0L, 100L, false)
        );
        tierRangeData.put(PricingTierCategory.AUTHENTICATION, tierDataList);

        SetupPricingTierRangeRequest request = new SetupPricingTierRangeRequest(
                List.of(new Country(123)),
                tierRangeData,
                new TiersSchedule(LocalDate.of(2025, 8, 3), LocalDate.of(2025, 8, 5))
        );

        Mockito.when(dialCodesRepository.findAlLByDialCodes(Set.of("123"))).thenReturn(Collections.emptyList());

        // when
        Mono<List<PricingTierRangeDto>> resultMono = setupPricingTierRangeUseCase.setup(request);

        // then
        StepVerifier.create(resultMono)
                .expectErrorMatches(throwable -> throwable instanceof CountryNotFoundException)
                .verify();
        Mockito.verify(tierRangeRepository, Mockito.never()).saveAll(Mockito.anyList());
        Mockito.verify(tierRangeRepository, Mockito.never()).findAllByCountriesAndCategories(Mockito.anySet(), Mockito.anySet());
        Mockito.verify(conflictDetectionUseCase, Mockito.never()).checkForConflictOnCreation(Mockito.anyMap(), Mockito.anyList(), Mockito.any());
    }

    @Test
    void setupTest_shouldThrowOnDuplicateTierName() {
        // given
        Map<PricingTierCategory, List<SetupPricingTierRangeRequest.TierRangeData>> tierRangeData = new HashMap<>();
        List<SetupPricingTierRangeRequest.TierRangeData> tierDataList = List.of(
                new SetupPricingTierRangeRequest.TierRangeData("Tier 1", 0L, 100L, false),
                new SetupPricingTierRangeRequest.TierRangeData("Tier 1", 101L, 200L, false)
        );
        tierRangeData.put(PricingTierCategory.AUTHENTICATION, tierDataList);

        SetupPricingTierRangeRequest request = new SetupPricingTierRangeRequest(
                List.of(new Country(48)),
                tierRangeData,
                new TiersSchedule(LocalDate.of(2025, 8, 3), LocalDate.of(2025, 8, 5))
        );

        DictionaryDialCode expectedDialCode = new DictionaryDialCode("48", "Poland", "PL");
        List<DictionaryDialCode> dialCodes = List.of(expectedDialCode);

        Mockito.when(dialCodesRepository.findAlLByDialCodes(Set.of("48"))).thenReturn(dialCodes);
        Mockito.when(conflictDetectionUseCase.checkForConflictOnCreation(Mockito.anyMap(), Mockito.anyList(), Mockito.any())).thenThrow(new PricingTierRangeException("Duplicate tier name"));

        // when
        Mono<List<PricingTierRangeDto>> resultMono = setupPricingTierRangeUseCase.setup(request);

        // then
        StepVerifier.create(resultMono)
                .expectErrorMatches(throwable ->
                        throwable instanceof PricingTierRangeException &&
                                throwable.getMessage().contains("Duplicate tier name"))
                .verify();
        Mockito.verify(tierRangeRepository, Mockito.never()).saveAll(Mockito.anyList());
    }

    @Test
    void setupTest_shouldThrowOnTierGap() {
        // given
        Map<PricingTierCategory, List<SetupPricingTierRangeRequest.TierRangeData>> tierRangeData = new HashMap<>();
        List<SetupPricingTierRangeRequest.TierRangeData> tierDataList = List.of(
                new SetupPricingTierRangeRequest.TierRangeData("Tier 1", 0L, 100L, false),
                new SetupPricingTierRangeRequest.TierRangeData("Tier 2", 110L, 200L, false) // Gap between 100 and 110
        );
        tierRangeData.put(PricingTierCategory.AUTHENTICATION, tierDataList);

        SetupPricingTierRangeRequest request = new SetupPricingTierRangeRequest(
                List.of(new Country(48)),
                tierRangeData,
                new TiersSchedule(LocalDate.of(2025, 8, 3), LocalDate.of(2025, 8, 5))
        );

        DictionaryDialCode expectedDialCode = new DictionaryDialCode("48", "Poland", "PL");
        List<DictionaryDialCode> dialCodes = List.of(expectedDialCode);

        Mockito.when(dialCodesRepository.findAlLByDialCodes(Set.of("48"))).thenReturn(dialCodes);
        Mockito.when(conflictDetectionUseCase.checkForConflictOnCreation(Mockito.anyMap(), Mockito.anyList(), Mockito.any())).thenThrow(new PricingTierRangeException("must start with lower = 101"));

        // when
        Mono<List<PricingTierRangeDto>> resultMono = setupPricingTierRangeUseCase.setup(request);

        // then
        StepVerifier.create(resultMono)
                .expectErrorMatches(throwable ->
                        throwable instanceof PricingTierRangeException &&
                                throwable.getMessage().contains("must start with lower = 101"))
                .verify();
        Mockito.verify(tierRangeRepository, Mockito.never()).saveAll(Mockito.anyList());
    }

    @Test
    void setupTest_shouldThrowOnUnlimitedUpperBoundNotLast() {
        // given
        Map<PricingTierCategory, List<SetupPricingTierRangeRequest.TierRangeData>> tierRangeData = new HashMap<>();
        List<SetupPricingTierRangeRequest.TierRangeData> tierDataList = List.of(
                new SetupPricingTierRangeRequest.TierRangeData("Tier 1", 0L, null, true),
                new SetupPricingTierRangeRequest.TierRangeData("Tier 2", 101L, 200L, false)
        );
        tierRangeData.put(PricingTierCategory.AUTHENTICATION, tierDataList);

        SetupPricingTierRangeRequest request = new SetupPricingTierRangeRequest(
                List.of(new Country(48)),
                tierRangeData,
                new TiersSchedule(LocalDate.of(2025, 8, 3), LocalDate.of(2025, 8, 5))
        );

        DictionaryDialCode expectedDialCode = new DictionaryDialCode("48", "Poland", "PL");
        List<DictionaryDialCode> dialCodes = List.of(expectedDialCode);

        Mockito.when(dialCodesRepository.findAlLByDialCodes(Set.of("48"))).thenReturn(dialCodes);
        Mockito.when(conflictDetectionUseCase.checkForConflictOnCreation(Mockito.anyMap(), Mockito.anyList(), Mockito.any())).thenThrow(new PricingTierRangeException("Tier with unlimited upper bound (Tier 1) must be the last tier"));

        // when
        Mono<List<PricingTierRangeDto>> resultMono = setupPricingTierRangeUseCase.setup(request);

        // then
        StepVerifier.create(resultMono)
                .expectErrorMatches(throwable ->
                        throwable instanceof PricingTierRangeException &&
                                throwable.getMessage().contains("unlimited upper bound"))
                .verify();
    }

}