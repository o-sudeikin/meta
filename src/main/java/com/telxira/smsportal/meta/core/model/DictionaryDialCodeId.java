package com.telxira.smsportal.meta.core.model;

import lombok.RequiredArgsConstructor;

import java.io.Serializable;

@RequiredArgsConstructor
public class DictionaryDialCodeId implements Serializable {
    private String dialCode;
    private String name;
    private String code;
}
