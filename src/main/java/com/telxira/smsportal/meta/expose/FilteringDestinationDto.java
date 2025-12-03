package com.telxira.smsportal.meta.expose;

import com.telxira.smsportal.meta.core.model.DestinationFilteringMode;
import com.telxira.smsportal.meta.core.model.MetaDestinationFilter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.UUID;

@Builder
public record FilteringDestinationDto(
        @Schema(description = "Filtering ID", example = "00000000-0000-0000-0000-000000000000")
        UUID id,
        @Schema(description = "Phone Number ID", example = "00000000-0000-0000-0000-000000000000")
        UUID phoneNumberExternalId,
        @Schema(description = "Destination", example = "12345")
        String destination,
        @Schema(description = "Filtering mode", example = "WHITELIST")
        DestinationFilteringMode filteringMode
) {
    public static FilteringDestinationDto from(MetaDestinationFilter entity) {
        return FilteringDestinationDto.builder()
                .id(entity.id())
                .phoneNumberExternalId(entity.phoneNumber().externalId())
                .filteringMode(entity.filteringMode())
                .destination(entity.destination())
                .build();
    }
}
