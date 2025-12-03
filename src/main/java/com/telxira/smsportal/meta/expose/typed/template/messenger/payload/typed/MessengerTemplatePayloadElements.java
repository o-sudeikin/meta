package com.telxira.smsportal.meta.expose.typed.template.messenger.payload.typed;

import com.telxira.smsportal.meta.expose.typed.template.messenger.MessengerTemplateMediaElement;

import java.util.List;

public interface MessengerTemplatePayloadElements {
    List<? extends MessengerTemplateMediaElement> getElements();
}
