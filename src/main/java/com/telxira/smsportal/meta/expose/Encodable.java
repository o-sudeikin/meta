package com.telxira.smsportal.meta.expose;

import java.util.Optional;
import java.util.function.Supplier;

import static java.util.Arrays.stream;

public interface Encodable {

    String encode();

    class Decoder {

        public static <T extends Enum<T> & Encodable, X extends Exception> T decode(Class<T> type, String code, Supplier<? extends X> exceptionSupplier) throws X {
            return decode(type, code).orElseThrow(exceptionSupplier);
        }

        public static <T extends Enum<T> & Encodable> T decodeOrNull(Class<T> type, String code) {
            return decode(type, code).orElse(null);
        }

        private static <T extends Enum<T> & Encodable> Optional<T> decode(Class<T> type, String code) {
            return stream(type.getEnumConstants())
                    .filter(c -> c.encode().equals(code))
                    .findFirst();
        }
    }
}
