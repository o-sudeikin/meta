package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.DestinationFilteringMode;
import com.telxira.smsportal.meta.core.require.MetaDestinationFilterRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class JpaMetaDestinationFilterEntityRepository implements MetaDestinationFilterRepository {

    private final MetaDestinationFilterEntityRepository repository;

    @Override
    public boolean doesDestinationExist(Long accountId, String destination, DestinationFilteringMode destinationFilteringMode) {
        return repository.existsByPhoneNumberIdAndDestinationAndFilteringMode(accountId, destination, destinationFilteringMode);
    }
}
