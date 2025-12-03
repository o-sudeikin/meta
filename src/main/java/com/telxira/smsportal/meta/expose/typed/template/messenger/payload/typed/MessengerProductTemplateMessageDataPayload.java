package com.telxira.smsportal.meta.expose.typed.template.messenger.payload.typed;

import com.telxira.smsportal.meta.expose.typed.template.messenger.MessengerTemplateType;
import com.telxira.smsportal.meta.expose.typed.template.messenger.payload.MessengerTemplateMessageDataPayload;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class MessengerProductTemplateMessageDataPayload extends MessengerTemplateMessageDataPayload{

  private String id;

  private MessengerProductTemplateMessageDataPayload() {
    super(MessengerTemplateType.PRODUCT);
  }

}
