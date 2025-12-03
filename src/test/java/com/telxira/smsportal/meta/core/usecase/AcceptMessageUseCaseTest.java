package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaImageMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTextMessage;
import com.telxira.smsportal.meta.core.usecase.AcceptMessageUseCase.MessageChecker;
import com.telxira.smsportal.meta.outbound.persistence.MetaPhoneNumberEntityRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static com.telxira.smsportal.meta.core.model.MessageDirection.INCOMING;
import static com.telxira.smsportal.meta.core.model.MessageDirection.OUTGOING;
import static com.telxira.smsportal.meta.core.usecase.AcceptMessageUseCase.MessageChecker.CheckResult.accepted;
import static com.telxira.smsportal.meta.core.usecase.AcceptMessageUseCase.MessageChecker.CheckResult.rejected;
import static java.util.Arrays.asList;
import static java.util.Optional.empty;
import static java.util.UUID.randomUUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;

class AcceptMessageUseCaseTest {

    private final MetaPhoneNumberEntityRepository phoneNumberEntityRepository = mock(MetaPhoneNumberEntityRepository.class);
    private final PricingCheckUseCase pricingCheckUseCase = mock(PricingCheckUseCase.class);
    private final DestinationFilteringCheckUseCase destinationFilteringCheckUseCase = mock(DestinationFilteringCheckUseCase.class);
    private final CreditCheckUseCase creditCheckUseCase = mock(CreditCheckUseCase.class);
    private final EnableDisableAccountCheckUseCase enableDisableAccountCheckUseCase = mock(EnableDisableAccountCheckUseCase.class);

    @Test
    public void shouldProceedMessageForAccountWithoutMessageCheckers() {
        // given
        var phoneNumber = new MetaPhoneNumber();
        var message = new MetaTextMessage();

        var acceptor = newAcceptMessageUseCase();

        // when
        var result = acceptor.canProceed(phoneNumber, message);

        // then
        assertTrue(result.canProceed());
        assertEquals(phoneNumber, result.phoneNumberToProceedWith());
        assertNull(result.rejectionReason());
    }

    @Test
    public void shouldProceedOrRejectMessageForAccountBasedOnMessageCheckers() {
        // given
        var phoneNumber = new MetaPhoneNumber();

        MessageChecker messageTypeChecker = (a, m) -> m.messageType() == MessageType.IMAGE
                ? rejected("Image messages are not accepted")
                : accepted();

        var acceptor = newAcceptMessageUseCase(messageTypeChecker);

        var textMessage = textMessage();

        // when
        var resultText = acceptor.canProceed(phoneNumber, textMessage);

        // then
        assertTrue(resultText.canProceed());
        assertEquals(phoneNumber, resultText.phoneNumberToProceedWith());
        assertNull(resultText.rejectionReason());

        // given
        var imageMessage = imageMessage();

        // when
        var resultImage = acceptor.canProceed(phoneNumber, imageMessage);

        // then
        var expectedReason = "Image messages are not accepted";

        assertFalse(resultImage.canProceed());
        assertNull(resultImage.phoneNumberToProceedWith());
        assertEquals(expectedReason, resultImage.rejectionReason());
    }

    @Test
    public void shouldProceedOrRejectMessageForAccountBasedOnMessageCheckersDirection() {
        // given
        var phoneNumber = new MetaPhoneNumber();

        MessageChecker messageTypeChecker = new MessageChecker() {
            @Override
            public CheckResult canProcessMessage(MetaPhoneNumber phoneNumber, MetaMessage message) {
                return message.messageType() == MessageType.IMAGE
                        ? rejected("Image messages are not accepted")
                        : accepted();
            }

            @Override
            public Set<MessageDirection> directions() {
                return Set.of(INCOMING);
            }
        };

        var acceptor = newAcceptMessageUseCase(messageTypeChecker);

        var textMessage = imageMessage().direction(OUTGOING);

        // when
        var resultText = acceptor.canProceed(phoneNumber, textMessage);

        // then
        assertTrue(resultText.canProceed());
        assertEquals(phoneNumber, resultText.phoneNumberToProceedWith());
        assertNull(resultText.rejectionReason());

        // given
        var imageMessage = imageMessage().direction(INCOMING);

        // when
        var resultImage = acceptor.canProceed(phoneNumber, imageMessage);

        // then
        var expectedReason = "Image messages are not accepted";

        assertFalse(resultImage.canProceed());
        assertNull(resultImage.phoneNumberToProceedWith());
        assertEquals(expectedReason, resultImage.rejectionReason());
    }

    @Test
    public void shouldRejectMessageForAccountBasedOnFirstMessageChecker() {
        // given
        var phoneNumber = new MetaPhoneNumber();

        MessageChecker firstMessageChecker = (a, m) -> m.messageType() == MessageType.IMAGE
                ? rejected("Image messages are not accepted by first checker")
                : accepted();

        MessageChecker secondMessageChecker = (a, m) -> m.messageType() == MessageType.IMAGE
                ? rejected("Image messages are not accepted by second checker")
                : accepted();

        var acceptor = newAcceptMessageUseCase(
                firstMessageChecker,
                secondMessageChecker
        );

        var imageMessage = imageMessage();

        // when
        var resultImage = acceptor.canProceed(phoneNumber, imageMessage);

        // then
        var expectedReason = "Image messages are not accepted by first checker";

        assertFalse(resultImage.canProceed());
        assertNull(resultImage.phoneNumberToProceedWith());
        assertEquals(expectedReason, resultImage.rejectionReason());
    }

    @Test
    public void shouldRejectMessageForAccountBasedOnFirstMessageCheckerAcceptingOrder() {
        // given
        var phoneNumber = new MetaPhoneNumber();

        MessageChecker firstMessageChecker = new MessageChecker() {
            @Override
            public CheckResult canProcessMessage(MetaPhoneNumber phoneNumber, MetaMessage message) {
                return message.messageType() == MessageType.IMAGE
                        ? rejected("Image messages are not accepted by first checker")
                        : accepted();
            }

            @Override
            public Integer order() {
                return 2;
            }
        };

        MessageChecker secondMessageChecker = new MessageChecker() {
            @Override
            public CheckResult canProcessMessage(MetaPhoneNumber phoneNumber, MetaMessage message) {
                return message.messageType() == MessageType.IMAGE
                        ? rejected("Image messages are not accepted by second checker")
                        : accepted();
            }

            @Override
            public Integer order() {
                return 1;
            }
        };

        var acceptor = newAcceptMessageUseCase(
                firstMessageChecker,
                secondMessageChecker
        );

        var imageMessage = imageMessage();

        // when
        var resultImage = acceptor.canProceed(phoneNumber, imageMessage);

        // then
        var expectedReason = "Image messages are not accepted by second checker";

        assertFalse(resultImage.canProceed());
        assertNull(resultImage.phoneNumberToProceedWith());
        assertEquals(expectedReason, resultImage.rejectionReason());
    }

    @Test
    public void shouldNotSendStatusForAccountOnIncomingMessage() {
        // given
        var phoneNumber = new MetaPhoneNumber();

        MessageChecker firstMessageChecker = (a, m) -> m.messageType() == MessageType.IMAGE
                ? rejected("Image messages are not accepted by first checker")
                : accepted();

        MessageChecker secondMessageChecker = (a, m) -> m.messageType() == MessageType.IMAGE
                ? rejected("Image messages are not accepted by second checker")
                : accepted();

        var acceptor = newAcceptMessageUseCase(
                firstMessageChecker,
                secondMessageChecker
        );

        var imageMessage = imageMessage().direction(INCOMING);

        // when
        var resultImage = acceptor.canProceed(phoneNumber, imageMessage);

        // then
        var expectedReason = "Image messages are not accepted by first checker";

        assertFalse(resultImage.canProceed());
        assertNull(resultImage.phoneNumberToProceedWith());
        assertEquals(expectedReason, resultImage.rejectionReason());
    }

    @Test
    public void shouldRejectMessageForAccountExternalIdWhenAccountDoesNotExist() {
        // given
        var accountExternalId = UUID.fromString("00000001-0002-0003-0004-000000000005");
        var message = new MetaTextMessage();

        var acceptor = newAcceptMessageUseCase();

        when(phoneNumberEntityRepository.findByExternalId(accountExternalId))
                .thenReturn(empty());

        // when
        var result = acceptor.canProceed(accountExternalId, message);

        // then
        assertFalse(result.canProceed());
        assertEquals("Phone number with ID=00000001-0002-0003-0004-000000000005 not found", result.rejectionReason());
    }

    @Test
    public void shouldProceedMessageForAccountExternalIdWithoutMessageCheckers() {
        // given
        var accountExternalId = randomUUID();
        var message = new MetaTextMessage();

        var acceptor = newAcceptMessageUseCase();

        var phoneNumber = new MetaPhoneNumber();

        when(phoneNumberEntityRepository.findByExternalId(accountExternalId))
                .thenReturn(Optional.of(phoneNumber));

        // when
        var result = acceptor.canProceed(accountExternalId, message);

        // then
        assertTrue(result.canProceed());
        assertEquals(phoneNumber, result.phoneNumberToProceedWith());
        assertNull(result.rejectionReason());
    }

    @Test
    public void shouldProceedOrRejectMessageForAccountExternalIdBasedOnMessageCheckers() {
        // given
        var accountExternalId = randomUUID();

        var phoneNumber = new MetaPhoneNumber();

        when(phoneNumberEntityRepository.findByExternalId(accountExternalId))
                .thenReturn(Optional.of(phoneNumber));

        MessageChecker messageTypeChecker = (a, m) -> m.messageType() == MessageType.IMAGE
                ? rejected("Image messages are not accepted")
                : accepted();

        var acceptor = newAcceptMessageUseCase(messageTypeChecker);

        var textMessage = textMessage();

        // when
        var resultText = acceptor.canProceed(accountExternalId, textMessage);

        // then
        assertTrue(resultText.canProceed());
        assertEquals(phoneNumber, resultText.phoneNumberToProceedWith());
        assertNull(resultText.rejectionReason());

        // given
        var imageMessage = imageMessage();

        // when
        var resultImage = acceptor.canProceed(accountExternalId, imageMessage);

        // then
        var expectedReason = "Image messages are not accepted";

        assertFalse(resultImage.canProceed());
        assertNull(resultImage.phoneNumberToProceedWith());
        assertEquals(expectedReason, resultImage.rejectionReason());
    }

    @Test
    public void shouldProceedOrRejectMessageForAccountExternalIdBasedOnMessageCheckersDirection() {
        // given
        var accountExternalId = randomUUID();

        var phoneNumber = new MetaPhoneNumber();

        when(phoneNumberEntityRepository.findByExternalId(accountExternalId))
                .thenReturn(Optional.of(phoneNumber));

        MessageChecker messageTypeChecker = new MessageChecker() {
            @Override
            public CheckResult canProcessMessage(MetaPhoneNumber phoneNumber, MetaMessage message) {
                return message.messageType() == MessageType.IMAGE
                        ? rejected("Image messages are not accepted")
                        : accepted();
            }

            @Override
            public Set<MessageDirection> directions() {
                return Set.of(INCOMING);
            }
        };

        var acceptor = newAcceptMessageUseCase(messageTypeChecker);

        var textMessage = imageMessage().direction(OUTGOING);

        // when
        var resultText = acceptor.canProceed(accountExternalId, textMessage);

        // then
        assertTrue(resultText.canProceed());
        assertEquals(phoneNumber, resultText.phoneNumberToProceedWith());
        assertNull(resultText.rejectionReason());

        // given
        var imageMessage = imageMessage().direction(INCOMING);

        // when
        var resultImage = acceptor.canProceed(accountExternalId, imageMessage);

        // then
        var expectedReason = "Image messages are not accepted";

        assertFalse(resultImage.canProceed());
        assertNull(resultImage.phoneNumberToProceedWith());
        assertEquals(expectedReason, resultImage.rejectionReason());
    }

    @Test
    public void shouldRejectMessageForAccountExternalIdBasedOnFirstMessageChecker() {
        // given
        var accountExternalId = randomUUID();

        var metaPhoneNumber = new MetaPhoneNumber();

        when(phoneNumberEntityRepository.findByExternalId(accountExternalId))
                .thenReturn(Optional.of(metaPhoneNumber));

        MessageChecker firstMessageChecker = (a, m) -> m.messageType() == MessageType.IMAGE
                ? rejected("Image messages are not accepted by first checker")
                : accepted();

        MessageChecker secondMessageChecker = (a, m) -> m.messageType() == MessageType.IMAGE
                ? rejected("Image messages are not accepted by second checker")
                : accepted();

        var acceptor = newAcceptMessageUseCase(
                firstMessageChecker,
                secondMessageChecker
        );

        var imageMessage = imageMessage();

        // when
        var resultImage = acceptor.canProceed(accountExternalId, imageMessage);

        // then
        var expectedReason = "Image messages are not accepted by first checker";

        assertFalse(resultImage.canProceed());
        assertNull(resultImage.phoneNumberToProceedWith());
        assertEquals(expectedReason, resultImage.rejectionReason());
    }

    @Test
    public void shouldRejectMessageForAccountExternalIdBasedOnFirstMessageCheckerAcceptingOrder() {
        // given
        var accountExternalId = randomUUID();

        var metaPhoneNumber = new MetaPhoneNumber();

        when(phoneNumberEntityRepository.findByExternalId(accountExternalId))
                .thenReturn(Optional.of(metaPhoneNumber));

        MessageChecker firstMessageChecker = new MessageChecker() {
            @Override
            public CheckResult canProcessMessage(MetaPhoneNumber account, MetaMessage message) {
                return message.messageType() == MessageType.IMAGE
                        ? rejected("Image messages are not accepted by first checker")
                        : accepted();
            }

            @Override
            public Integer order() {
                return 2;
            }
        };

        MessageChecker secondMessageChecker = new MessageChecker() {
            @Override
            public CheckResult canProcessMessage(MetaPhoneNumber account, MetaMessage message) {
                return message.messageType() == MessageType.IMAGE
                        ? rejected("Image messages are not accepted by second checker")
                        : accepted();
            }

            @Override
            public Integer order() {
                return 1;
            }
        };

        var acceptor = newAcceptMessageUseCase(
                firstMessageChecker,
                secondMessageChecker
        );

        var imageMessage = imageMessage();

        // when
        var resultImage = acceptor.canProceed(accountExternalId, imageMessage);

        // then
        var expectedReason = "Image messages are not accepted by second checker";

        assertFalse(resultImage.canProceed());
        assertNull(resultImage.phoneNumberToProceedWith());
        assertEquals(expectedReason, resultImage.rejectionReason());
    }

    @Test
    public void shouldNotSendStatusForAccountExternalIdOnIncomingMessage() {
        // given
        var accountExternalId = randomUUID();

        var phoneNumber = new MetaPhoneNumber();

        when(phoneNumberEntityRepository.findByExternalId(accountExternalId))
                .thenReturn(Optional.of(phoneNumber));

        MessageChecker firstMessageChecker = (a, m) -> m.messageType() == MessageType.IMAGE
                ? rejected("Image messages are not accepted by first checker")
                : accepted();

        MessageChecker secondMessageChecker = (a, m) -> m.messageType() == MessageType.IMAGE
                ? rejected("Image messages are not accepted by second checker")
                : accepted();

        var acceptor = newAcceptMessageUseCase(
                firstMessageChecker,
                secondMessageChecker
        );

        var imageMessage = imageMessage().direction(INCOMING);

        // when
        var resultImage = acceptor.canProceed(accountExternalId, imageMessage);

        // then
        var expectedReason = "Image messages are not accepted by first checker";

        assertFalse(resultImage.canProceed());
        assertNull(resultImage.phoneNumberToProceedWith());
        assertEquals(expectedReason, resultImage.rejectionReason());
    }

    @Test
    void testCheckersAreFilteredCorrectlyIncomingMessage() {
        AcceptMessageUseCase acceptMessageUseCase = newAcceptMessageUseCase(pricingCheckUseCase, destinationFilteringCheckUseCase,
                creditCheckUseCase, enableDisableAccountCheckUseCase);
        MetaPhoneNumber phoneNumber = new MetaPhoneNumber()
                .account(new MetaAccount())
                .externalId(randomUUID())
                .source(randomUUID().toString())
                .phoneNumber("fake")
                .name("name");
        MetaMessage testMessageIncoming = new MetaTextMessage()
                .direction(INCOMING)
                .target(new MetaTarget()
                        .externalId(randomUUID())
                        .phoneNumber(new MetaPhoneNumber())
                        .metaDestination(
                                new MetaDestination()
                                        .countryCode(48)
                                        .destination("48123456789")
                        ));

        when(destinationFilteringCheckUseCase.order()).thenReturn(1);
        when(pricingCheckUseCase.order()).thenReturn(2);
        when(creditCheckUseCase.order()).thenReturn(3);
        when(enableDisableAccountCheckUseCase.order()).thenReturn(4);

        when(destinationFilteringCheckUseCase.directions()).thenReturn(Set.of(MessageDirection.INCOMING));
        when(pricingCheckUseCase.directions()).thenReturn(Set.of(MessageDirection.OUTGOING));
        when(enableDisableAccountCheckUseCase.directions()).thenReturn(Set.of(MessageDirection.INCOMING));
        when(creditCheckUseCase.directions()).thenReturn(Set.of(MessageDirection.INCOMING));

        when(destinationFilteringCheckUseCase.canProcessMessage(phoneNumber, testMessageIncoming))
                .thenReturn(AcceptMessageUseCase.MessageChecker.CheckResult.accepted());
        when(pricingCheckUseCase.canProcessMessage(phoneNumber, testMessageIncoming))
                .thenReturn(AcceptMessageUseCase.MessageChecker.CheckResult.accepted());
        when(enableDisableAccountCheckUseCase.canProcessMessage(phoneNumber, testMessageIncoming))
                .thenReturn(AcceptMessageUseCase.MessageChecker.CheckResult.accepted());
        when(creditCheckUseCase.canProcessMessage(phoneNumber, testMessageIncoming)).
                thenReturn(AcceptMessageUseCase.MessageChecker.CheckResult.accepted());

        acceptMessageUseCase.canProceed(phoneNumber, testMessageIncoming);

        verify(destinationFilteringCheckUseCase, times(1)).canProcessMessage(phoneNumber, testMessageIncoming);
        verify(pricingCheckUseCase, never()).canProcessMessage(phoneNumber, testMessageIncoming);
        verify(enableDisableAccountCheckUseCase, times(1)).canProcessMessage(phoneNumber, testMessageIncoming);
        verify(creditCheckUseCase, times(1)).canProcessMessage(phoneNumber, testMessageIncoming);
    }

    @Test
    void testCheckersAreFilteredCorrectlyForOutgoingMessage() {
        AcceptMessageUseCase acceptMessageUseCase = newAcceptMessageUseCase(pricingCheckUseCase, destinationFilteringCheckUseCase,
                creditCheckUseCase, enableDisableAccountCheckUseCase);
        MetaPhoneNumber phoneNumber = new MetaPhoneNumber()
                .account(new MetaAccount())
                .externalId(randomUUID())
                .source(randomUUID().toString())
                .phoneNumber("fake")
                .name("name");
        MetaMessage testMessageOutgoing = new MetaTextMessage()
                .direction(OUTGOING)
                .target(new MetaTarget()
                        .externalId(randomUUID())
                        .phoneNumber(new MetaPhoneNumber())
                        .metaDestination(
                                new MetaDestination()
                                        .countryCode(48)
                                        .destination("48123456789")
                        ));
        when(destinationFilteringCheckUseCase.order()).thenReturn(1);
        when(pricingCheckUseCase.order()).thenReturn(2);
        when(creditCheckUseCase.order()).thenReturn(3);
        when(enableDisableAccountCheckUseCase.order()).thenReturn(4);

        when(destinationFilteringCheckUseCase.directions()).thenReturn(Set.of(MessageDirection.OUTGOING));
        when(pricingCheckUseCase.directions()).thenReturn(Set.of(MessageDirection.OUTGOING));
        when(enableDisableAccountCheckUseCase.directions()).thenReturn(Set.of(MessageDirection.OUTGOING));
        when(creditCheckUseCase.directions()).thenReturn(Set.of(MessageDirection.OUTGOING));

        when(destinationFilteringCheckUseCase.canProcessMessage(phoneNumber, testMessageOutgoing))
                .thenReturn(AcceptMessageUseCase.MessageChecker.CheckResult.accepted());
        when(pricingCheckUseCase.canProcessMessage(phoneNumber, testMessageOutgoing))
                .thenReturn(AcceptMessageUseCase.MessageChecker.CheckResult.accepted());
        when(enableDisableAccountCheckUseCase.canProcessMessage(phoneNumber, testMessageOutgoing))
                .thenReturn(AcceptMessageUseCase.MessageChecker.CheckResult.accepted());
        when(creditCheckUseCase.canProcessMessage(phoneNumber, testMessageOutgoing)).
                thenReturn(AcceptMessageUseCase.MessageChecker.CheckResult.accepted());

        acceptMessageUseCase.canProceed(phoneNumber, testMessageOutgoing);

        verify(destinationFilteringCheckUseCase, times(1)).canProcessMessage(phoneNumber, testMessageOutgoing);
        verify(pricingCheckUseCase, times(1)).canProcessMessage(phoneNumber, testMessageOutgoing);
        verify(enableDisableAccountCheckUseCase, times(1)).canProcessMessage(phoneNumber, testMessageOutgoing);
        verify(creditCheckUseCase, times(1)).canProcessMessage(phoneNumber, testMessageOutgoing);
    }

    private AcceptMessageUseCase newAcceptMessageUseCase(MessageChecker... messageCheckers) {
        return new AcceptMessageUseCase(phoneNumberEntityRepository, asList(messageCheckers));
    }

    private static MetaMessage textMessage() {
        return setMessageDetails(new MetaTextMessage());
    }

    private static MetaMessage imageMessage() {
        return setMessageDetails(new MetaImageMessage());
    }

    private static MetaMessage setMessageDetails(MetaMessage message) {
        return message
                .direction(OUTGOING)
                .target(new MetaTarget()
                        .metaDestination(new MetaDestination()));
    }
}
