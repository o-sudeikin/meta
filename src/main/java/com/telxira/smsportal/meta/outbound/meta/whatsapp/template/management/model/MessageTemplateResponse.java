package com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model;

import java.util.List;


public record MessageTemplateResponse(
        List<TemplateResponse> data,
        Paging paging
) {
    //empty by design
}

