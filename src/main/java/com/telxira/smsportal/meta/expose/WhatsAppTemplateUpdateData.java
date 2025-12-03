package com.telxira.smsportal.meta.expose;

import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.MessageTemplateUpdateRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WhatsAppTemplateUpdateData {
    private UUID templateId;
    private MessageTemplateUpdateRequest message;
}
