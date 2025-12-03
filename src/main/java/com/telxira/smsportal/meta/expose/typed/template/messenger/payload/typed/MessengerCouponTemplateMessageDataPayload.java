package com.telxira.smsportal.meta.expose.typed.template.messenger.payload.typed;

import com.telxira.smsportal.meta.expose.typed.template.messenger.MessengerTemplateType;
import com.telxira.smsportal.meta.expose.typed.template.messenger.payload.MessengerTemplateMessageDataPayload;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class MessengerCouponTemplateMessageDataPayload extends MessengerTemplateMessageDataPayload{

  private String title;
  private String subtitle;
  private String couponCode;
  private String couponUrl;
  private String couponUrlButtonTitle;
  private String couponPreMessage;
  private String imageUrl;
  private String payload;

  private MessengerCouponTemplateMessageDataPayload() {
    super(MessengerTemplateType.COUPON);
  }

}
