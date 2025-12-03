package com.telxira.smsportal.meta.expose.typed.template.messenger.button;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.telxira.smsportal.meta.expose.typed.template.messenger.button.typed.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "type")
@JsonSubTypes({@JsonSubTypes.Type(value = MessengerTemplateWebUrlButton.class, name = "web_url"),
        @JsonSubTypes.Type(value = MessengerTemplatePostbackButton.class, name = "postback"),
        @JsonSubTypes.Type(value = MessengerTemplateCallButton.class, name = "phone_number"),
        @JsonSubTypes.Type(value = MessengerTemplateShareButton.class, name = "element_share"),
        @JsonSubTypes.Type(value = MessengerTemplateLogInButton.class, name = "account_link"),
        @JsonSubTypes.Type(value = MessengerTemplateLogOutButton.class, name = "account_unlink")
})
@Data
@NoArgsConstructor
public abstract class MessengerTemplateButton {
    private MessengerButtonType type;

    public MessengerTemplateButton(MessengerButtonType templateType) {
        this.type = templateType;
    }
}
