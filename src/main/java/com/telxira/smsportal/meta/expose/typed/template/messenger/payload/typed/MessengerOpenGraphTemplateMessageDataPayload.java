package com.telxira.smsportal.meta.expose.typed.template.messenger.payload.typed;

import com.telxira.smsportal.meta.expose.typed.template.messenger.MessengerTemplateType;
import com.telxira.smsportal.meta.expose.typed.template.messenger.MessengerTopElementStyle;
import com.telxira.smsportal.meta.expose.typed.template.messenger.button.MessengerTemplateButton;
import com.telxira.smsportal.meta.expose.typed.template.messenger.payload.MessengerTemplateMessageDataPayload;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class MessengerOpenGraphTemplateMessageDataPayload extends MessengerTemplateMessageDataPayload {

  private List<MessengerOpenGraphObject> elements;
  private MessengerTopElementStyle topElementStyle;
  private List<MessengerTemplateButton> buttons;

  private MessengerOpenGraphTemplateMessageDataPayload() {
    super(MessengerTemplateType.OPEN_GRAPH);
  }

  private record MessengerOpenGraphObject( String url, List<MessengerTemplateButton> buttons){
    //empty by design
  }

}
