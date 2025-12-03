package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

import java.nio.ByteBuffer;

public interface WhatsAppMediaFile {

    interface CreateSession {

        @Builder
        record Request(
                String accessToken,
                SessionCreationRequest sessionCreationRequest
        ) {
            // empty by design
        }

        record Response(
                String id
        ) {
            // empty by design
        }
    }

    interface UploadFile {

        @Builder
        record Request(
                String accessToken,
                String uploadSessionId,
                ByteBuffer content
        ) {
            // empty by design
        }

        record Response(
                @JsonProperty("h") String handle
        ) {
            // empty by design
        }
    }
}
