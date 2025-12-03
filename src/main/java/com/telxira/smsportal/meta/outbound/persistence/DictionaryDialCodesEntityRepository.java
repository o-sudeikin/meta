package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.DictionaryDialCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface DictionaryDialCodesEntityRepository extends JpaRepository<DictionaryDialCode, String> {

    List<DictionaryDialCode> findAllByDialCode(String dialCode);

    Optional<DictionaryDialCode> findByCode(String code);

    List<DictionaryDialCode> findAllByCodeIn(Set<String> countryCodes);

    List<DictionaryDialCode> findAllByDialCodeIn(Set<String> dialCodes);
}
