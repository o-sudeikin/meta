package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.MessageDirection;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.usecase.AcceptMessageUseCase.MessageChecker;
import lombok.extern.slf4j.Slf4j;

import java.util.Set;

import static com.telxira.smsportal.meta.core.model.MessageDirection.OUTGOING;
import static com.telxira.smsportal.meta.core.usecase.AcceptMessageUseCase.MessageChecker.CheckResult.accepted;

@Slf4j
public class CreditCheckUseCase implements MessageChecker {

    @Override
    public CheckResult canProcessMessage(MetaPhoneNumber account, MetaMessage message) {
        //TODO: For now it is only a mock and pass through all messages.
        //      But target implementation for credit check should go here.
        log.info("Credit check passed. Can process a new message for account {}", account.externalId());
        return accepted();
    }

    @Override
    public Set<MessageDirection> directions() {
        return Set.of(OUTGOING);
    }
}
