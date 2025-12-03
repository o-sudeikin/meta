package com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.header;

import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.header.types.HeaderTypeDocument;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.header.types.HeaderTypeImage;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.header.types.HeaderTypeVideo;
import lombok.Builder;


@Builder
public record Header(
        HeaderType type,
        String text,
        HeaderTypeDocument document,
        HeaderTypeImage image,
        HeaderTypeVideo video
) {
    // empty by design
}
