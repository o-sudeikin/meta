package com.telxira.smsportal.meta.expose.typed.template.messenger.button.typed;

import com.telxira.smsportal.meta.expose.typed.template.messenger.button.MessengerButtonType;
import com.telxira.smsportal.meta.expose.typed.template.messenger.button.MessengerTemplateButton;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class MessengerTemplateCallButton extends MessengerTemplateButton {

  private String title;
  private String payload;

  private MessengerTemplateCallButton() {
    super(MessengerButtonType.PHONE_NUMBER);
  }

}
