package com.telxira.smsportal.meta.expose.typed.template.messenger.button.typed;

import com.telxira.smsportal.meta.expose.typed.template.messenger.button.MessengerButtonType;
import com.telxira.smsportal.meta.expose.typed.template.messenger.button.MessengerTemplateButton;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class MessengerTemplateLogOutButton extends MessengerTemplateButton {

  private MessengerTemplateLogOutButton() {
    super(MessengerButtonType.ACCOUNT_UNLINK);
  }

}
