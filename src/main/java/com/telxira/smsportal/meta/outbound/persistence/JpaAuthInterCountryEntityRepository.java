package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.AuthInterCountry;
import com.telxira.smsportal.meta.core.require.AuthInterCountryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaAuthInterCountryEntityRepository implements AuthInterCountryRepository {

    private final AuthInterCountryEntityRepository repository;

    @Override
    public List<AuthInterCountry> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<AuthInterCountry> findByCallingCode(int callingCode) {
        return repository.findByCallingCode(callingCode);
    }

    @Override
    public AuthInterCountry save(AuthInterCountry authInterCountry) {
        return repository.save(authInterCountry);
    }

}
