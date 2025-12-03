package com.telxira.smsportal.meta.expose.typed.template.component.register.example;

import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
@Data
public class WhatsAppRegisterBodyTemplateComponentExample {

    private List<List<String>> body_text;

}
