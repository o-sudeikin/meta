package com.telxira.smsportal.meta.expose.typed.template.messenger.payload.typed;

import com.telxira.smsportal.meta.expose.typed.template.messenger.MessengerTemplateType;
import com.telxira.smsportal.meta.expose.typed.template.messenger.button.MessengerTemplateButton;
import com.telxira.smsportal.meta.expose.typed.template.messenger.payload.MessengerTemplateMessageDataPayload;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class MessengerButtonTemplateMessageDataPayload extends MessengerTemplateMessageDataPayload {

  private String text;
  private List<MessengerTemplateButton> buttons;

  private MessengerButtonTemplateMessageDataPayload() {
    super(MessengerTemplateType.BUTTON);
  }

}
