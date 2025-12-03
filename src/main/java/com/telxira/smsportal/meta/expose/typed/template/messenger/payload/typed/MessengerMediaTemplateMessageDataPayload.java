package com.telxira.smsportal.meta.expose.typed.template.messenger.payload.typed;

import com.telxira.smsportal.meta.expose.typed.template.messenger.MessengerTemplateMediaType;
import com.telxira.smsportal.meta.expose.typed.template.messenger.MessengerTemplateType;
import com.telxira.smsportal.meta.expose.typed.template.messenger.payload.MessengerTemplateMessageDataPayload;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class MessengerMediaTemplateMessageDataPayload extends MessengerTemplateMessageDataPayload{

  private MessengerTemplateMediaType mediaType;
  private String url;

  private MessengerMediaTemplateMessageDataPayload() {
    super(MessengerTemplateType.MEDIA);
  }

}
