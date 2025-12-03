package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.message.CountedElements;
import com.telxira.smsportal.meta.core.model.message.CountedElementsPerDate;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.core.require.MetaMessageRepository;
import com.telxira.smsportal.meta.expose.StatisticsCountFilters;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
public class CountConversationsUseCase {

    private final MetaMessageRepository messageRepository;
    private final MetaAccountRepository accountRepository;

    public Flux<CountedElements> countConversations(
            String businessAccountId, StatisticsCountFilters filters
    ) {
        return accountIsNotWhatsApp(businessAccountId)
                ? Flux.empty()
                : Flux.fromIterable(messageRepository.countConversations(businessAccountId, filters));
    }

    public Flux<CountedElementsPerDate> countConversationsPerDay(
            String businessAccountId, StatisticsCountFilters filters
    ) {
        return accountIsNotWhatsApp(businessAccountId)
                ? Flux.empty()
                : Flux.fromIterable(messageRepository.countConversationsPerDay(businessAccountId, filters));
    }

    private boolean accountIsNotWhatsApp(String businessAccountId) {
        Optional<MetaAccount> foundAccount = accountRepository.findByBusinessAccountId(businessAccountId);

        if (foundAccount.isPresent() && foundAccount.get().channel() != ChannelType.WHATSAPP) {
            log.info("Conversation statistics can only be obtained from a WHATSAPP channel account");
            return true;
        }

        return false;
    }

}
