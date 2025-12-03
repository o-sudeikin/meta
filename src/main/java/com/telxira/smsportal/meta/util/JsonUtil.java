package com.telxira.smsportal.meta.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;

public class JsonUtil {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    private JsonUtil() {
    }

    /**
     * Converts a Java object to a JSON string.
     *
     * @param object the Java object to serialize
     * @return the JSON string representation of the object
     * @throws IllegalArgumentException if the serialization fails
     */
    public static String toJson(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to convert object " + object + " to JSON", e);
        }
    }

    /**
     * Converts a JSON string to a Java object of the specified type.
     *
     * @param json the JSON string
     * @param clazz the class of the type to deserialize into
     * @param <T> the type of the returned object
     * @return the Java object deserialized from the JSON string
     * @throws IllegalArgumentException if the deserialization fails
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (IOException e) {
            throw new IllegalArgumentException("Failed to convert JSON " + json + " to object of " + clazz, e);
        }
    }
}
