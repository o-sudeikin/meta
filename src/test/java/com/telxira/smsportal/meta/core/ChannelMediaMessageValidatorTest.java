package com.telxira.smsportal.meta.core;

import com.telxira.smsportal.meta.core.require.ChannelMediaMessageValidator;
import com.telxira.smsportal.meta.core.require.ChannelMessageValidator;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.expose.typed.MediaMessageDataPayload;
import com.telxira.smsportal.meta.outbound.fileservice.RemoteFileDownloader;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import reactor.core.publisher.Mono;

import java.net.URL;
import java.util.Map;

import static com.telxira.smsportal.meta.core.require.ChannelMessageValidator.ValidationResult.invalid;
import static com.telxira.smsportal.meta.core.require.ChannelMessageValidator.ValidationResult.valid;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RequiredArgsConstructor
public abstract class ChannelMediaMessageValidatorTest<T extends MediaMessageDataPayload> {

    protected static final RemoteFileDownloader FILE_DOWNLOADER = mock(RemoteFileDownloader.class);

    protected final ChannelMediaMessageValidator validator;
    protected abstract T sampleValidMessage(String link);

    protected abstract String sampleValidContentType();
    
    @Test
    void shouldAcceptMessage() {
        when(FILE_DOWNLOADER.getFileMetadata(any(URL.class))).thenReturn(Mono.just(
                Map.of(
                        HttpHeaders.CONTENT_TYPE, sampleValidContentType(),
                        HttpHeaders.CONTENT_LENGTH, "10"
                )
        ));

        ChannelMessageValidator.ValidationResult result = validator.isValid(OutgoingMessageData.builder().message(sampleValidMessage("https://example.com")).build());

        assertEquals(valid(), result);
    }

    @Test
    void shouldRejectMessageWithEmptyLink() {
        ChannelMessageValidator.ValidationResult result = validator.isValid(OutgoingMessageData.builder().message(sampleValidMessage("")).build());

        assertEquals(invalid("Message link is blank"), result);
    }

    @Test
    void shouldRejectMessageWithNullLink() {
        ChannelMessageValidator.ValidationResult result = validator.isValid(OutgoingMessageData.builder().message(sampleValidMessage(null)).build());

        assertEquals(invalid("Message link is blank"), result);
    }

    @Test
    void shouldRejectMessageWithInvalidContentType() {
        when(FILE_DOWNLOADER.getFileMetadata(any(URL.class))).thenReturn(Mono.just(
                Map.of(
                        HttpHeaders.CONTENT_TYPE, "invalid content type",
                        HttpHeaders.CONTENT_LENGTH, "10"
                )
        ));

        ChannelMessageValidator.ValidationResult result = validator.isValid(OutgoingMessageData.builder().message(sampleValidMessage("https://example.com")).build());

        assertTrue(result.description().startsWith("Invalid content type! Actual: "), result.description());
    }

    @Test
    void shouldRejectMessageWithTooLargeContentLength() {
        when(FILE_DOWNLOADER.getFileMetadata(any(URL.class))).thenReturn(Mono.just(
                Map.of(
                        HttpHeaders.CONTENT_TYPE, sampleValidContentType(),
                        HttpHeaders.CONTENT_LENGTH, String.valueOf(Long.MAX_VALUE)
                )
        ));

        ChannelMessageValidator.ValidationResult result = validator.isValid(OutgoingMessageData.builder().message(sampleValidMessage("https://example.com")).build());

        assertTrue(result.description().startsWith("Media is too large! Maximum size is"), result.description());
    }

    @Test
    void shouldRejectMessageWithInvalidContentLength() {
        when(FILE_DOWNLOADER.getFileMetadata(any(URL.class))).thenReturn(Mono.just(
                Map.of(
                        HttpHeaders.CONTENT_TYPE, sampleValidContentType(),
                        HttpHeaders.CONTENT_LENGTH, "invalid length"
                )
        ));

        ChannelMessageValidator.ValidationResult result = validator.isValid(OutgoingMessageData.builder().message(sampleValidMessage("https://example.com")).build());

        assertEquals(invalid("Failed to get headers for url: https://example.com"), result);
    }

    @Test
    void shouldRejectMessageWithNullMetadata() {
        when(FILE_DOWNLOADER.getFileMetadata(any(URL.class))).thenReturn(Mono.just(Map.of()));

        ChannelMessageValidator.ValidationResult result = validator.isValid(OutgoingMessageData.builder().message(sampleValidMessage("https://example.com")).build());

        assertEquals(invalid("Failed to get headers for url: https://example.com"), result);
    }

    @Test
    void shouldRejectMessageWithMonoEmpty() {
        when(FILE_DOWNLOADER.getFileMetadata(any(URL.class))).thenReturn(Mono.empty());

        ChannelMessageValidator.ValidationResult result = validator.isValid(OutgoingMessageData.builder().message(sampleValidMessage("https://example.com")).build());

        assertEquals(invalid("Failed to get headers for url: https://example.com"), result);
    }

    @Test
    void shouldRejectMessageWithMonoError() {
        when(FILE_DOWNLOADER.getFileMetadata(any(URL.class))).thenReturn(Mono.error(RuntimeException::new));

        ChannelMessageValidator.ValidationResult result = validator.isValid(OutgoingMessageData.builder().message(sampleValidMessage("https://example.com")).build());

        assertEquals(invalid("Failed to get headers for url: https://example.com"), result);
    }

}
