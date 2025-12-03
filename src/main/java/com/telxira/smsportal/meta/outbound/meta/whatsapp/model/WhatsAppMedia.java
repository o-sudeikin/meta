package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import lombok.Builder;
import lombok.experimental.Delegate;
import reactor.core.publisher.Flux;

import java.nio.ByteBuffer;


@Builder
public record WhatsAppMedia(
        @Delegate MediaInfo info,
        Flux<ByteBuffer> buffer
) {
    // empty by design
}
