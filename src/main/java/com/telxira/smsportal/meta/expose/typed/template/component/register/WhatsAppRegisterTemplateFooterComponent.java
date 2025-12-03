package com.telxira.smsportal.meta.expose.typed.template.component.register;

import com.telxira.smsportal.meta.expose.typed.template.WhatsAppRegisterComponentType;
import com.telxira.smsportal.meta.expose.typed.template.WhatsAppRegisterTemplateComponent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class WhatsAppRegisterTemplateFooterComponent extends WhatsAppRegisterTemplateComponent {

    @Min(value = 1, message = "Code expiration must be at least 1 minute")
    @Max(value = 90, message = "Code expiration not must be at greater 90 minutes")
    private Integer code_expiration_minutes;

    public WhatsAppRegisterTemplateFooterComponent() {
        super(WhatsAppRegisterComponentType.FOOTER, null);
    }
}
