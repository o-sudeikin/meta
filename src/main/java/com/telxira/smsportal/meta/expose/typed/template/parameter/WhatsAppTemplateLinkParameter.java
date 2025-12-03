package com.telxira.smsportal.meta.expose.typed.template.parameter;

import com.fasterxml.jackson.annotation.JsonIgnore;

public interface WhatsAppTemplateLinkParameter {
    @JsonIgnore
    String getLink();

    @JsonIgnore
    void setLink(String link);
}
