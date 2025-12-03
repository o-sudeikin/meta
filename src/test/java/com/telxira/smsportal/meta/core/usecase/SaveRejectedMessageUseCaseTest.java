package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.MetaDestination;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.MetaTarget;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageRepository;
import com.telxira.smsportal.meta.core.usecase.tenancy.MetaTargetUseCase;
import com.telxira.smsportal.meta.expose.StatusType;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaveRejectedMessageUseCaseTest {
    @Mock
    private MetaTargetUseCase metaTargetUseCase;

    @Mock
    private MetaMessageRepository messageRepository;

    @InjectMocks
    private SaveRejectedMessageUseCase saveRejectedMessageUSeCase;

    @Mock
    private MetaPhoneNumber phoneNumber;

    @Mock
    private MetaMessage message;

    @Mock
    private MetaTarget target;

    private MetaDestination destination;

    @BeforeEach
    void setUp() {
        destination = new MetaDestination();
        destination.destination("destination");
        destination.countryCode(1);
    }


    @Test
    void testSaveRejectedMessage_shouldCreateTargetAndSaveMessage_whenTargetNotFound() {
        when(message.metaDestination()).thenReturn(destination);
        when(metaTargetUseCase.findByAccountAndDestination(phoneNumber, destination)).thenReturn(Optional.empty());
        when(metaTargetUseCase.create(phoneNumber, destination)).thenReturn(target);

        when(message.target(target)).thenReturn(message);
        when(messageRepository.save(message)).thenReturn(message);

        Optional<MetaMessage> result = saveRejectedMessageUSeCase.saveRejectedMessage(phoneNumber, message);

        assertTrue(result.isPresent());
        assertEquals(message, result.get());

        verify(metaTargetUseCase, times(1)).findByAccountAndDestination(phoneNumber, destination);
        verify(messageRepository, times(1)).save(message);
        verify(message, times(1)).recentStatus(StatusType.REJECTED);
    }

    @Test
    void testSaveRejectedMessage_shouldReturnEmpty_whenPersistenceFails() {
        when(message.metaDestination()).thenReturn(destination);
        when(metaTargetUseCase.findByAccountAndDestination(phoneNumber, destination)).thenReturn(Optional.of(target));
        when(message.target(target)).thenReturn(message);
        when(messageRepository.save(message)).thenThrow(new PersistenceException("DB error"));

        Optional<MetaMessage> result = saveRejectedMessageUSeCase.saveRejectedMessage(phoneNumber, message);

        assertTrue(result.isEmpty());

        verify(messageRepository, times(1)).save(message);
    }
}
