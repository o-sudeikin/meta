package com.telxira.smsportal.meta.core.model.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Getter
@Setter
@Accessors(chain = true)
public class FeeUpdateRequestData {

    @NotNull
    BigDecimal fee;

}
