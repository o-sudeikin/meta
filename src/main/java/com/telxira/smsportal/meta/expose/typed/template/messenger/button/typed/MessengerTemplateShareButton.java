package com.telxira.smsportal.meta.expose.typed.template.messenger.button.typed;

import com.telxira.smsportal.meta.expose.typed.template.messenger.button.MessengerButtonType;
import com.telxira.smsportal.meta.expose.typed.template.messenger.button.MessengerTemplateButton;
import com.telxira.smsportal.meta.expose.typed.template.messenger.payload.typed.MessengerGenericTemplateMessageDataPayload;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class MessengerTemplateShareButton extends MessengerTemplateButton {

  private MessengerGenericTemplateMessageDataPayload shareContents;

  private MessengerTemplateShareButton() {
    super(MessengerButtonType.ELEMENT_SHARE);
  }

}
