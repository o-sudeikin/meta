package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.DictionaryDialCode;
import com.telxira.smsportal.meta.core.require.DictionaryDialCodesRepository;
import com.telxira.smsportal.pricing.core.service.DialCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@RequiredArgsConstructor
@Component
public class JPADialCodesEntityRepository implements DictionaryDialCodesRepository {

    private final DialCodeService dialCodeService;
    private final DictionaryDialCodesEntityRepository repository;

    @Override
    public List<DictionaryDialCode> findAll() {
        return repository.findAll();
    }

    @Override
    public List<DictionaryDialCode> findAllByDialCode(String dialCode) {
        return repository.findAllByDialCode(dialCode);
    }

    @Override
    public Optional<DictionaryDialCode> findByDialCode(String dialCode) {
        return dialCodeService.findDictionaryDialCode(findAllByDialCode(dialCode));
    }

    @Override
    public Optional<DictionaryDialCode> findByCountryCode(String countryCode) {
        return repository.findByCode(countryCode);
    }

    @Override
    public List<DictionaryDialCode> findAllByCountryCodes(Set<String> countryCodes) {
        return repository.findAllByCodeIn(countryCodes);
    }

    @Override
    public List<DictionaryDialCode> findAlLByDialCodes(Set<String> dialCodes) {
        return repository.findAllByDialCodeIn(dialCodes);
    }

}
