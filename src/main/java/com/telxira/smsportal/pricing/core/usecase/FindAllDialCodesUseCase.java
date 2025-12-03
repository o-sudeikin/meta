package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.meta.core.require.DictionaryDialCodesRepository;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.DialCodeDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FindAllDialCodesUseCase {

    private final DictionaryDialCodesRepository dictionaryDialCodesRepository;

    public Mono<List<DialCodeDto>> findAll() {
        return Mono.fromCallable(() -> dictionaryDialCodesRepository.findAll().stream().map(DialCodeDto::from).toList())
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<Map<String, DialCodeDto>> findAllMapByCode() {
        return Mono.fromCallable(() ->
                        dictionaryDialCodesRepository.findAll().stream().map(DialCodeDto::from).toList()
                        .stream().collect(Collectors.toMap(DialCodeDto::countryCode, d -> d)))
                .subscribeOn(Schedulers.boundedElastic());
    }

}
