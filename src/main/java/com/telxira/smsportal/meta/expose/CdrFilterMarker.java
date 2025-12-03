package com.telxira.smsportal.meta.expose;

import java.util.List;
import java.util.Set;

public record CdrFilterMarker(
        Set<String> senderIds,
        List<String> destinations,
        Set<String> accounts,
        Set<StatusType> lastStatuses
) {
}
