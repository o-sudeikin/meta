package com.telxira.smsportal.meta.expose.typed.template.component.register.example;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class WhatsAppRegisterHeaderTemplateComponentExample {

    private List<String> header_handle;
    private List<String> header_text;

}
