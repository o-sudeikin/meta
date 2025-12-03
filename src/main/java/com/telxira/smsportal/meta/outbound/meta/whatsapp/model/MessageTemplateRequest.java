package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class MessageTemplateRequest {
    List<String> fields;
    private  String afterCursor;

    public String getCommaSeparatedFields() {
        return String.join(",", fields);
    }
}
