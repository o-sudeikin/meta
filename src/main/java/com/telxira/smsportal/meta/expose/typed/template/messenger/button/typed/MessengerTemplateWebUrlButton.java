package com.telxira.smsportal.meta.expose.typed.template.messenger.button.typed;

import com.telxira.smsportal.meta.expose.typed.template.messenger.MessengerWebviewHeightRatio;
import com.telxira.smsportal.meta.expose.typed.template.messenger.MessengerWebviewShareButtonState;
import com.telxira.smsportal.meta.expose.typed.template.messenger.button.MessengerButtonType;
import com.telxira.smsportal.meta.expose.typed.template.messenger.button.MessengerTemplateButton;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class MessengerTemplateWebUrlButton extends MessengerTemplateButton {

  private String title;
  private String url;
  private MessengerWebviewHeightRatio webviewHeightRatio;
  private Boolean messengerExtensions;
  private String fallbackUrl;
  private MessengerWebviewShareButtonState webviewShareButtonState;

  private MessengerTemplateWebUrlButton() {
    super(MessengerButtonType.WEB_URL);
  }

}
