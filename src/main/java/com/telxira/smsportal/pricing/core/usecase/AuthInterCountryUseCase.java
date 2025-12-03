package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.meta.core.model.AuthInterCountry;
import com.telxira.smsportal.meta.core.model.DictionaryDialCode;
import com.telxira.smsportal.meta.core.require.AuthInterCountryRepository;
import com.telxira.smsportal.meta.core.require.DictionaryDialCodesRepository;
import com.telxira.smsportal.pricing.core.model.CountryNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthInterCountryUseCase {

    private final AuthInterCountryRepository authInterCountryRepository;
    private final DictionaryDialCodesRepository dictionaryDialCodesRepository;

    public Mono<List<AuthInterCountry>> findAll() {
        return Mono.fromCallable(authInterCountryRepository::findAll);
    }

    public Mono<AuthInterCountry> findByCallingCodeAuthInterCountries(int callingCode) {
        Optional<AuthInterCountry> byCallingCode = authInterCountryRepository.findByCallingCode(callingCode);
        return byCallingCode
                .map(Mono::just)
                .orElseGet(() -> Mono.error(new CountryNotFoundException("Country not found")));
    }

    public Mono<AuthInterCountry> save(AuthInterCountry authInterCountry) {
        return Mono.fromCallable(() ->
                        dictionaryDialCodesRepository.findByDialCode(authInterCountry.getCallingCode().toString()))
                .flatMap(optionalDialCode -> {
                    if (optionalDialCode.isEmpty()) {
                        return Mono.error(new CountryNotFoundException("Country not found"));
                    }
                    DictionaryDialCode dictionaryDialCode = optionalDialCode.get();
                    authInterCountry.setCountryName(dictionaryDialCode.getName());
                    return Mono.fromCallable(() -> authInterCountryRepository.save(authInterCountry));
                })
                .subscribeOn(Schedulers.boundedElastic());
    }


}
