package com.telxira.smsportal.meta.expose.tenancy;

import io.swagger.v3.oas.annotations.media.Schema;
import com.telxira.smsportal.meta.core.model.MetaTenant;
import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record MetaTenantDto(
        @Schema(description = "Account ID", example = "00000000-0000-0000-0000-000000000000")
        UUID customerUuid,
        @Schema(example = "2023-12-18T13:06:17.411563400Z")
        Instant createdAt,
        @Schema(example = "2023-12-18T13:06:17.411563400Z")
        Instant updatedAt
) {
    public static MetaTenantDto from(MetaTenant tenant) {
        return MetaTenantDto.builder()
                .customerUuid(tenant.getExternalId())
                .updatedAt(tenant.getUpdatedAt())
                .createdAt(tenant.getCreatedAt())
                .build();
    }
}
