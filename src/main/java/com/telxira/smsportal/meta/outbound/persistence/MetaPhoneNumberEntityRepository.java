package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MetaPhoneNumberEntityRepository extends JpaRepository<MetaPhoneNumber, Long> {

    Optional<MetaPhoneNumber> findByExternalId(UUID externalId);

    Optional<MetaPhoneNumber> findBySource(String source);

    List<MetaPhoneNumber> findByAccount_TenantExternalId(UUID tenantId);

    List<MetaPhoneNumber> findAllByAccount_businessAccountId(String businessAccoutId);

    List<MetaPhoneNumber> findAllByAccount(MetaAccount account);


}
