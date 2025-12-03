package com.telxira.smsportal.meta.expose;

import jakarta.validation.constraints.NotNull;

public record FileIdDto(
        @NotNull String fileId) {
}
