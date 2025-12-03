package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.usecase.AcceptMessageUseCase.MessageChecker;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class EnableDisableAccountCheckUseCase implements MessageChecker {

    @Override
    public CheckResult canProcessMessage(MetaPhoneNumber phoneNumber, MetaMessage message) {
        return phoneNumber.account().isDisabled() ?
                CheckResult.rejected("Account " + phoneNumber.account().businessAccountId() + " is disabled") : CheckResult.accepted();
    }
}
