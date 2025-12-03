package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.require.MessageLastFetchTimeRepository;
import com.telxira.smsportal.meta.core.vo.AccountId;
import com.telxira.smsportal.meta.expose.UnreadConversationDTO;
import com.telxira.smsportal.meta.outbound.persistence.MetaPhoneNumberEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class UnreadConversationGetUseCase {

    private final MetaPhoneNumberEntityRepository metaPhoneNumberEntityRepository;
    private final MessageLastFetchTimeRepository messageLastFetchTimeRepository;

    public List<UnreadConversationDTO> findAllByExternalTenantId(UUID externalTenantId) {
        var phoneNumberIds = metaPhoneNumberEntityRepository.findByAccount_TenantExternalId(externalTenantId)
                .stream()
                .map(account -> AccountId.of(account.externalId()))
                .collect(Collectors.toUnmodifiableSet());

        return messageLastFetchTimeRepository.findAllByAccountIdInWithAtLeastOneUnreadMessage(phoneNumberIds)
                .stream()
                .map(data -> new UnreadConversationDTO(data.getAccountId(), data.getTargetId()))
                .toList();
    }
}
