package com.telxira.smsportal.meta.expose.typed.template.messenger.payload.typed;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.telxira.smsportal.meta.expose.typed.template.messenger.MessengerTemplateTemplateItem;
import com.telxira.smsportal.meta.expose.typed.template.messenger.MessengerTemplateType;
import com.telxira.smsportal.meta.expose.typed.template.messenger.payload.MessengerTemplateMessageDataPayload;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class MessengerReceiptTemplateMessageDataPayload extends MessengerTemplateMessageDataPayload implements MessengerTemplatePayloadElements {

    private String recipientName;
    private String orderNumber;
    private String paymentMethod;
    private String currency;
    private MessengerTemplateSummary summary;
    private MessengerTemplateAddress address;
    private List<MessengerTemplateTemplateItem> elements;
    private List<MessengerTemplateAdjustment> adjustments;
    private String merchantName;
    private String orderUrl;
    private Boolean sharable;

    private MessengerReceiptTemplateMessageDataPayload() {
        super(MessengerTemplateType.RECEIPT);
    }


    private record MessengerTemplateAddress(
            @JsonProperty("street_1") String street1, String city, String postalCode, String state, String country,
            @JsonProperty("street_2") String street2) {
        //empty by design
    }

    private record MessengerTemplateSummary(Float totalCost, Float subtotal, Float totalTax, Float shippingCost) {
        //empty by design
    }

    private record MessengerTemplateAdjustment(String name, Float amount) {
        //empty by design
    }
}
