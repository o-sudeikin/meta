package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import lombok.*;
import org.springframework.util.CollectionUtils;

import java.util.List;

public interface ChannelMessageValidator {

    ChannelType channel();

    MessageType messageType();

    default ValidationResult isValid(OutgoingMessageData message) {
        return ValidationResult.invalid("%s message is unsupported in %s channel".formatted(messageType(), channel()));
    }

    @ToString
    @Data
    @Builder
    class ValidationResult {

        private final List<String> errors;

        public String description() {
            if (errors == null) return null;

            return String.join(" and ", errors);
        }

        public boolean isValid() {
            return CollectionUtils.isEmpty(errors);
        }

        public static ValidationResult valid() {
            return ValidationResult.builder().errors(List.of()).build();
        }

        public static ValidationResult invalid(List<String> errors) {
            return ValidationResult.builder()
                    .errors(errors)
                    .build();
        }

        public static ValidationResult invalid(String error) {
            return ValidationResult.invalid(List.of(error));
        }

    }

}
