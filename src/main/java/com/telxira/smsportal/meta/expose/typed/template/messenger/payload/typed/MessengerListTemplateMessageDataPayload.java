package com.telxira.smsportal.meta.expose.typed.template.messenger.payload.typed;

import com.telxira.smsportal.meta.expose.typed.template.messenger.MessengerTemplateTemplateElement;
import com.telxira.smsportal.meta.expose.typed.template.messenger.MessengerTemplateType;
import com.telxira.smsportal.meta.expose.typed.template.messenger.MessengerTopElementStyle;
import com.telxira.smsportal.meta.expose.typed.template.messenger.button.MessengerTemplateButton;
import com.telxira.smsportal.meta.expose.typed.template.messenger.payload.MessengerTemplateMessageDataPayload;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class MessengerListTemplateMessageDataPayload extends MessengerTemplateMessageDataPayload implements MessengerTemplatePayloadElements{

  private List<MessengerTemplateTemplateElement> elements;
  private MessengerTopElementStyle topElementStyle;
  private List<MessengerTemplateButton> buttons;

  private MessengerListTemplateMessageDataPayload() {
    super(MessengerTemplateType.LIST);
  }

}
