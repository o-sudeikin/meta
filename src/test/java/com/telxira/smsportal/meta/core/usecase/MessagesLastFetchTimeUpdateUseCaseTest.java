package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.require.MessagingSystem;
import com.telxira.smsportal.meta.core.vo.AccountId;
import com.telxira.smsportal.meta.core.vo.TargetId;
import com.telxira.smsportal.meta.outbound.messaging.AMQPConfig;
import com.telxira.smsportal.meta.outbound.persistence.MessageLastFetchTimeEntityRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.MockBeans;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;

@AutoConfigureTestDatabase(replace = NONE)
@MockBeans({@MockBean(AMQPConfig.class), @MockBean(MessagingSystem.class)})
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Disabled
class MessagesLastFetchTimeUpdateUseCaseTest  {
    private static final AccountId ACCOUNT_ID = AccountId.of(UUID.fromString("11111111-0000-0000-0000-000000000000"));
    private static final TargetId TARGET_ID = TargetId.of(UUID.fromString("11111111-0000-0000-0000-111111111111"));

    private static final AccountId SECOND_ACCOUNT_ID = AccountId.of(UUID.fromString("22222222-0000-0000-0000-000000000000"));
    private static final TargetId SECOND_TARGET_ID = TargetId.of(UUID.fromString("22222222-0000-0000-0000-111111111111"));

    @Autowired
    private MessagesLastFetchTimeUpdateUseCase unreadMessagesCounterUpdateUseCase;

    @Autowired
    private MessageLastFetchTimeEntityRepository lastFetchTimeEntityRepository;

    @AfterEach
    void cleanup() {
        lastFetchTimeEntityRepository.deleteAll();
    }

    @BeforeEach
    void cleanupBefore() {
        lastFetchTimeEntityRepository.deleteAll();
    }

    @Test
    void newTimeFetchInfoShouldBeStored() {
        unreadMessagesCounterUpdateUseCase.setNowAsLastFetchTime(ACCOUNT_ID, TARGET_ID);

        var result = lastFetchTimeEntityRepository.findByAccountIdAndTargetId(ACCOUNT_ID.value(), TARGET_ID.value());

        assertThat(result).isNotNull();
        assertThat(result.isPresent()).isTrue();
        assertThat(result.get().getLastFetchTime()).isBefore(Instant.now());
    }

    @Test
    void existingTimeFetchInfoShouldBeUpdated() {
        unreadMessagesCounterUpdateUseCase.setNowAsLastFetchTime(ACCOUNT_ID, TARGET_ID);
        var firstFetchTimeInfo = lastFetchTimeEntityRepository.findByAccountIdAndTargetId(ACCOUNT_ID.value(), TARGET_ID.value());

        unreadMessagesCounterUpdateUseCase.setNowAsLastFetchTime(ACCOUNT_ID, TARGET_ID);
        var secondFetchTimeInfo = lastFetchTimeEntityRepository.findByAccountIdAndTargetId(ACCOUNT_ID.value(), TARGET_ID.value());

        assertThat(lastFetchTimeEntityRepository.count()).isEqualTo(1);
        assertThat(firstFetchTimeInfo).isNotNull();
        assertThat(secondFetchTimeInfo).isNotNull();
        assertThat(firstFetchTimeInfo.isPresent()).isTrue();
        assertThat(secondFetchTimeInfo.isPresent()).isTrue();
        assertThat(secondFetchTimeInfo.get().getLastFetchTime()).isAfter(firstFetchTimeInfo.get().getLastFetchTime());
    }

    @Test
    void secondFetchTimeInfoShouldBeStored() {
        unreadMessagesCounterUpdateUseCase.setNowAsLastFetchTime(ACCOUNT_ID, TARGET_ID);
        unreadMessagesCounterUpdateUseCase.setNowAsLastFetchTime(SECOND_ACCOUNT_ID, SECOND_TARGET_ID);

        assertThat(lastFetchTimeEntityRepository.count()).isEqualTo(2);
    }
}
