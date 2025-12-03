package com.telxira.smsportal.meta.expose.typed.template.messenger;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@Data
public class MessengerTemplateTemplateItem extends MessengerTemplateMediaElement {
    private Float price;
    private String subtitle;
    private Integer quantity;
    private String currency;
}
