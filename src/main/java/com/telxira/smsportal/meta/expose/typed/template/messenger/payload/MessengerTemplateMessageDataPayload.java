package com.telxira.smsportal.meta.expose.typed.template.messenger.payload;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.telxira.smsportal.meta.expose.typed.template.messenger.MessengerTemplateType;
import com.telxira.smsportal.meta.expose.typed.template.messenger.payload.typed.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "templateType")
@JsonSubTypes({@JsonSubTypes.Type(value = MessengerGenericTemplateMessageDataPayload.class, name = "generic"),
        @JsonSubTypes.Type(value = MessengerReceiptTemplateMessageDataPayload.class, name = "receipt"),
        @JsonSubTypes.Type(value = MessengerButtonTemplateMessageDataPayload.class, name = "button"),
        @JsonSubTypes.Type(value = MessengerCouponTemplateMessageDataPayload.class, name = "coupon"),
        @JsonSubTypes.Type(value = MessengerListTemplateMessageDataPayload.class, name = "list"),
        @JsonSubTypes.Type(value = MessengerMediaTemplateMessageDataPayload.class, name = "media"),
        @JsonSubTypes.Type(value = MessengerProductTemplateMessageDataPayload.class, name = "product"),
        @JsonSubTypes.Type(value = MessengerOpenGraphTemplateMessageDataPayload.class, name = "open_graph")})
@Data
@NoArgsConstructor
public abstract class MessengerTemplateMessageDataPayload{
    private MessengerTemplateType templateType;

    public MessengerTemplateMessageDataPayload(MessengerTemplateType templateType) {
        this.templateType = templateType;
    }


}
