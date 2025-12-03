package com.telxira.smsportal.meta.expose.typed.template.messenger.button.typed;

import com.telxira.smsportal.meta.expose.typed.template.messenger.button.MessengerButtonType;
import com.telxira.smsportal.meta.expose.typed.template.messenger.button.MessengerTemplateButton;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class MessengerTemplateLogInButton extends MessengerTemplateButton {

  private String url;

  private MessengerTemplateLogInButton() {
    super(MessengerButtonType.ACCOUNT_LINK);
  }

}
