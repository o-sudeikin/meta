package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import lombok.*;

// https://developers.facebook.com/docs/whatsapp/cloud-api/support/error-codes/
@Getter
public class SendMessageErrorResponse {

    private ErrorInfo error;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ErrorInfo {

        private String message;
        private String type;
        private Integer code;
        private ErrorData errorData;
        private Integer errorSubcode;
        private String fbtraceId;

        @Data
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        public static class ErrorData {
            private String messagingProduct;
            private String details;
        }

        public static ErrorInfo error(String message) {
            return ErrorInfo.builder()
                    .message(message)
                    .build();
        }
    }
}
