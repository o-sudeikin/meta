package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.DestinationFilteringMode;
import com.telxira.smsportal.meta.core.model.MetaDestinationFilter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MetaDestinationFilterEntityRepository extends JpaRepository<MetaDestinationFilter, UUID> {

    List<MetaDestinationFilter> findAllByPhoneNumberExternalId(UUID accountExternalId);

    boolean existsByPhoneNumberIdAndDestinationAndFilteringMode(Long accountId, String phoneNumber, DestinationFilteringMode phoneNumberFilteringMode);
}
