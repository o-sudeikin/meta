package com.telxira.smsportal.meta.expose.typed.template.messenger;

import com.telxira.smsportal.meta.expose.typed.template.messenger.button.MessengerButtonType;
import com.telxira.smsportal.meta.expose.typed.template.messenger.button.MessengerTemplateButton;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
public class MessengerTemplateTemplateElement extends MessengerTemplateMediaElement {
    private String subtitle;
    private MessengerTemplateElementDefaultAction defaultAction;
    private List<MessengerTemplateButton> buttons;

    private record MessengerTemplateElementDefaultAction(MessengerButtonType type, String url,
                                                         MessengerWebviewHeightRatio webviewHeightRatio,
                                                         Boolean messengerExtensions, String fallbackUrl,
                                                         MessengerWebviewShareButtonState webviewShareButtonState) {
        //empty by design
    }
}
