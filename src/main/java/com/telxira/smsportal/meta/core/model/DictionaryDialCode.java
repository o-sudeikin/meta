package com.telxira.smsportal.meta.core.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import lombok.*;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@IdClass(DictionaryDialCodeId.class)
public class DictionaryDialCode {

    @Id
    private String dialCode;
    @Id
    private String name;
    @Id
    private String code;

}