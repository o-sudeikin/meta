package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.core.model.DestinationFilteringMode;

public interface MetaDestinationFilterRepository {
    boolean doesDestinationExist(Long accountId, String destination, DestinationFilteringMode destinationFilteringMode);
}
