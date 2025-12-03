package com.telxira.smsportal.meta.outbound.grpc;

import com.telxira.smsportal.meta.core.model.SmsCampaignStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class SmsCampaignStatusesGrpcRepositoryTest {

    @Test
    @DisplayName("Parses Date With And Without Seconds")
    void testParsesDateWithAndWithoutSeconds() throws Exception {
        SmsCampaignStatusesGrpcRepository repository = new SmsCampaignStatusesGrpcRepository();

        Method method = SmsCampaignStatusesGrpcRepository.class
                .getDeclaredMethod("buildSmsCampaignStatus", com.telxira.SmsMessage.class);
        method.setAccessible(true);

        String[] dates = {
                "2025-07-31T09:35",
                "2025-07-31T09:35:42",
                "2025-07-31T09:35:42.123"
        };

        for (String date : dates) {
            com.telxira.SmsMessage msg =
                    com.telxira.SmsMessage.newBuilder()
                            .setId(1L)
                            .setSender("Alice")
                            .setReceiver("Bob")
                            .setMessage("Hello")
                            .setNumParts(1)
                            .setLastStatus("DELIVERED")
                            .setCreateDateTime(date)
                            .build();

            Object result = assertDoesNotThrow(() -> method.invoke(repository, msg),
                    "Parsing should not throw for: " + date);

            assertNotNull(result);
            assertTrue(result instanceof SmsCampaignStatus);

            SmsCampaignStatus status = (SmsCampaignStatus) result;
            Instant parsed = status.createdAt();

            assertNotNull(parsed, "createdAt must not be null for: " + date);
        }
    }
}