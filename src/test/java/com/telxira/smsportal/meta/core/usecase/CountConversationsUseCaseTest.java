package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.message.CountedElements;
import com.telxira.smsportal.meta.core.model.message.CountedElementsPerDate;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.core.require.MetaMessageRepository;
import com.telxira.smsportal.meta.expose.StatisticsCountFilters;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class CountConversationsUseCaseTest {

    private final MetaMessageRepository messageRepository = mock(MetaMessageRepository.class);
    private final MetaAccountRepository accountRepository = mock(MetaAccountRepository.class);

    private final CountConversationsUseCase conversationsUseCase = new CountConversationsUseCase(
            messageRepository,
            accountRepository
    );

    @ParameterizedTest
    @EnumSource(value = ChannelType.class, names = {"MESSENGER", "INSTAGRAM"})
    void shouldIgnoreCountingConversations(ChannelType channel) {
        var accountExternalId = "123455";

        when(accountRepository.findByBusinessAccountId(accountExternalId))
                .thenReturn(Optional.of(
                        MetaAccount.builder()
                                .channel(channel)
                                .build()
                ));

        List<CountedElements> conversations = conversationsUseCase.countConversations(
                accountExternalId,
                StatisticsCountFilters.builder()
                        .from(LocalDate.of(2023, 11, 28))
                        .to(LocalDate.of(2023, 11, 29))
                        .build()
        ).collectList().block();

        assertNotNull(conversations);

        assertTrue(conversations.isEmpty());

        verify(messageRepository, never()).countConversations(any(), any());
    }

    @Test
    void shouldCountConversationsFromWhatsappChannel() {
        var accountExternalId = "123451234";

        when(accountRepository.findByBusinessAccountId(accountExternalId))
                .thenReturn(Optional.of(
                        MetaAccount.builder()
                                .channel(ChannelType.WHATSAPP)
                                .build()
                ));

        StatisticsCountFilters countFilters = StatisticsCountFilters.builder()
                .from(LocalDate.of(2023, 11, 28))
                .to(LocalDate.of(2023, 11, 29))
                .build();

        conversationsUseCase.countConversations(
                accountExternalId,
                countFilters
        ).collectList().block();

        verify(messageRepository).countConversations(accountExternalId, countFilters);
    }

    @ParameterizedTest
    @EnumSource(value = ChannelType.class, names = {"MESSENGER", "INSTAGRAM"})
    void shouldIgnoreCountingConversationPerDay(ChannelType channel) {
        var accountExternalId = "123423465";

        when(accountRepository.findByBusinessAccountId(accountExternalId))
                .thenReturn(Optional.of(
                        MetaAccount.builder()
                                .channel(channel)
                                .build()
                ));

        List<CountedElementsPerDate> conversations = conversationsUseCase.countConversationsPerDay(
                accountExternalId,
                StatisticsCountFilters.builder()
                        .from(LocalDate.of(2023, 11, 28))
                        .to(LocalDate.of(2023, 11, 29))
                        .build()
        ).collectList().block();

        assertNotNull(conversations);

        assertTrue(conversations.isEmpty());

        verify(messageRepository, never()).countConversations(any(), any());
    }

    @Test
    void shouldCountConversationsPerDayFromWhatsappChannel() {
        var accountExternalId = "234566667";

        when(accountRepository.findByBusinessAccountId(accountExternalId))
                .thenReturn(Optional.of(
                        MetaAccount.builder()
                                .channel(ChannelType.WHATSAPP)
                                .build()
                ));

        StatisticsCountFilters countFilters = StatisticsCountFilters.builder()
                .from(LocalDate.of(2023, 11, 28))
                .to(LocalDate.of(2023, 11, 29))
                .build();

        conversationsUseCase.countConversationsPerDay(
                accountExternalId,
                countFilters
        ).collectList().block();

        verify(messageRepository).countConversationsPerDay(accountExternalId, countFilters);
    }

}
