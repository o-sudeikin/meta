package com.telxira.smsportal.meta.expose.typed.template.parameter;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class WhatsAppTemplateDocumentParameterData extends WhatsAppTemplateMediaParameterData{

    private String filename;

}
