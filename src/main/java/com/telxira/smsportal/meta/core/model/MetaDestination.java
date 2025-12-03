package com.telxira.smsportal.meta.core.model;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.experimental.Accessors;

@Accessors(fluent = true, chain = true)
@Data
@Embeddable
public class MetaDestination {

    @NotBlank
    private String destination;

    private Integer countryCode;
}
