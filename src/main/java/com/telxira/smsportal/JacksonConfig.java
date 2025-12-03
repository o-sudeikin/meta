package com.telxira.smsportal;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import static com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL;
import static com.fasterxml.jackson.databind.PropertyNamingStrategies.SNAKE_CASE;
import static io.cloudevents.jackson.JsonFormat.getCloudEventJacksonModule;

@Configuration
public class JacksonConfig {

    public static final String META_OBJECT_MAPPER = "metaObjectMapper";

    @Primary
    @Bean
    public ObjectMapper objectMapper() {
        return defaultObjectMapper();
    }

    @Bean(META_OBJECT_MAPPER)
    public ObjectMapper metaObjectMapper() {
        return defaultObjectMapper()
                .setPropertyNamingStrategy(SNAKE_CASE)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    }

    public static ObjectMapper defaultObjectMapper() {
        return new ObjectMapper()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
                .setSerializationInclusion(NON_NULL)
                .registerModule(new JavaTimeModule())
                .registerModule(getCloudEventJacksonModule(false, true));
    }
}
