package com.telxira.smsportal.meta.expose.typed.template.messenger.payload.typed;

import com.telxira.smsportal.meta.expose.typed.template.messenger.MessengerTemplateImageAspectRatio;
import com.telxira.smsportal.meta.expose.typed.template.messenger.MessengerTemplateTemplateElement;
import com.telxira.smsportal.meta.expose.typed.template.messenger.MessengerTemplateType;
import com.telxira.smsportal.meta.expose.typed.template.messenger.payload.MessengerTemplateMessageDataPayload;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class MessengerGenericTemplateMessageDataPayload extends MessengerTemplateMessageDataPayload implements MessengerTemplatePayloadElements{

  private List<MessengerTemplateTemplateElement> elements;
  private MessengerTemplateImageAspectRatio imageAspectRatio;
  private Boolean sharable;

  private MessengerGenericTemplateMessageDataPayload() {
    super(MessengerTemplateType.GENERIC);
  }

}
