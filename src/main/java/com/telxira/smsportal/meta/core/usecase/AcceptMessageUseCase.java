package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.MessageDirection;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.usecase.AcceptMessageUseCase.MessageChecker.CheckResult;
import com.telxira.smsportal.meta.outbound.persistence.MetaPhoneNumberEntityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.telxira.smsportal.meta.core.usecase.AcceptMessageUseCase.CanProceedResult.canProceedWithAccount;
import static com.telxira.smsportal.meta.core.usecase.AcceptMessageUseCase.CanProceedResult.cannotProceed;
import static com.telxira.smsportal.meta.core.usecase.AcceptMessageUseCase.MessageChecker.CheckResult.accepted;
import static java.util.Comparator.comparing;
import static org.apache.commons.collections4.CollectionUtils.emptyIfNull;

@Slf4j
@RequiredArgsConstructor
public class AcceptMessageUseCase {

    private final MetaPhoneNumberEntityRepository phoneNumberEntityRepository;
    private final List<MessageChecker> messageCheckers;

    public CanProceedResult canProceed(UUID phoneNumberExternalId, MetaMessage message) {
        var phoneNumber = phoneNumberEntityRepository.findByExternalId(phoneNumberExternalId);
        if (phoneNumber.isEmpty()) {
            log.info("Cannot find phone number with given ID: {}", phoneNumberExternalId);
            return cannotProceed("Phone number with ID=" + phoneNumberExternalId + " not found");
        }
        return canProceed(phoneNumber.get(), message);
    }

    public CanProceedResult canProceed(MetaPhoneNumber phoneNumber, MetaMessage message) {
        CheckResult result = checkUntilFirstRejection(phoneNumber, message);
        if (result.rejected()) {
            log.info(
                    "{} message for phone number {} and target {} rejected. Reason: {}",
                    message.direction(), phoneNumber.externalId(), message.destination(), result.reason
            );
            return cannotProceed(result.reason);
        }
        return canProceedWithAccount(phoneNumber);
    }

    private CheckResult checkUntilFirstRejection(MetaPhoneNumber phoneNumber, MetaMessage message) {
        return emptyIfNull(messageCheckers).stream()
                .sorted(comparing(MessageChecker::order))
                .filter(checker -> checker.directions().contains(message.direction()))
                .map(checker -> checker.canProcessMessage(phoneNumber, message))
                .filter(CheckResult::rejected)
                .findFirst()
                .orElse(accepted());
    }

    public record CanProceedResult(
            boolean canProceed,
            MetaPhoneNumber phoneNumberToProceedWith,
            String rejectionReason
    ) {
        public static CanProceedResult canProceedWithAccount(MetaPhoneNumber phoneNumber) {
            return new CanProceedResult(true, phoneNumber, null);
        }

        public static CanProceedResult cannotProceed(String rejectionReason) {
            return new CanProceedResult(false, null, rejectionReason);
        }
    }

    public interface MessageChecker {

        CheckResult canProcessMessage(MetaPhoneNumber account, MetaMessage message);

        default Integer order() {
            return Ordered.LOWEST_PRECEDENCE;
        }

        default Set<MessageDirection> directions() {
            return Set.of(MessageDirection.values());
        }

        record CheckResult(
                Status status,
                String reason
        ) {

            public boolean rejected() {
                return status == Status.REJECTED;
            }

            public static CheckResult accepted() {
                return new CheckResult(Status.ACCEPTED, null);
            }

            public static CheckResult rejected(String reason) {
                return new CheckResult(Status.REJECTED, reason);
            }

            private enum Status {
                ACCEPTED, REJECTED;
            }
        }
    }
}
