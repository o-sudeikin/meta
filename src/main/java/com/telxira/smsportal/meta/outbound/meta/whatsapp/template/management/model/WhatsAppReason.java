package com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model;

public enum WhatsAppReason {
    ABUSIVE_CONTENT,
    INCORRECT_CATEGORY,
    INVALID_FORMAT,
    NONE,
    SCAM;

    public TemplateStatus getTemplateStatus() {
        return this == NONE
                ? TemplateStatus.APPROVED
                : TemplateStatus.REJECTED;
    }
}
