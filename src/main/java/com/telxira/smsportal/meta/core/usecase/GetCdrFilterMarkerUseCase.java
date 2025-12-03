package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.DictionaryDialCode;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.require.DictionaryDialCodesRepository;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.core.vo.TenantId;
import com.telxira.smsportal.meta.expose.CdrFilterMarker;
import com.telxira.smsportal.meta.expose.StatusType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.*;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Component
public class GetCdrFilterMarkerUseCase {
    private final DictionaryDialCodesRepository dialCodesRepository;
    private final MetaAccountRepository metaAccountRepository;

    public Mono<CdrFilterMarker> generateMarker(TenantId tenantId) {
        Set<StatusType> statuses = new HashSet<>(Arrays.stream(StatusType.values()).toList());
        //remove PREPARED because it's internal status
        statuses.remove(StatusType.PREPARED);
        List<String> destinations = dialCodesRepository.findAll().stream()
                .map(DictionaryDialCode::getName)
                .sorted(String::compareTo)
                .toList();

        List<MetaAccount> metaAccounts = getMetaAccounts(tenantId.value());
        Set<String> businessAccounts = metaAccounts.stream()
                .map(MetaAccount::businessAccountId)
                .collect(Collectors.toSet());

        Set<String> senderIds = metaAccounts.stream()
                .map(MetaAccount::name)
                .collect(Collectors.toSet());

        CdrFilterMarker result = new CdrFilterMarker(senderIds, destinations, businessAccounts, statuses);
        return Mono.just(result);

    }

    private List<MetaAccount> getMetaAccounts(UUID tenantExternalId) {
        return tenantExternalId != null
                ? metaAccountRepository.findAllByTenantExternalId(tenantExternalId)
                : metaAccountRepository.findAll();
    }
}
