package com.telxira.smsportal.meta.expose.typed.template.messenger;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public abstract class MessengerTemplateMediaElement {
    private String title;
    private String imageUrl;
}
