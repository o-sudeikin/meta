package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.core.model.DictionaryDialCode;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface DictionaryDialCodesRepository {

    List<DictionaryDialCode> findAll();

    List<DictionaryDialCode> findAllByDialCode(String dialCode);

    Optional<DictionaryDialCode> findByDialCode(String dialCode);

    Optional<DictionaryDialCode> findByCountryCode(String countryCode);

    List<DictionaryDialCode> findAllByCountryCodes(Set<String> countryCodes);

    List<DictionaryDialCode> findAlLByDialCodes(Set<String> dialCodes);
}
