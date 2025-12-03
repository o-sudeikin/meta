package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.expose.typed.MediaMessageDataPayload;
import com.telxira.smsportal.meta.outbound.fileservice.RemoteFileDownloader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.Map;
import java.util.Set;

import static com.telxira.smsportal.meta.core.require.ChannelMessageValidator.ValidationResult.invalid;
import static com.telxira.smsportal.meta.core.require.ChannelMessageValidator.ValidationResult.valid;

@Slf4j
@RequiredArgsConstructor
public abstract class ChannelMediaMessageValidator implements ChannelMessageValidator {

    private final RemoteFileDownloader remoteFileDownloader;

    protected ValidationResult isMediaValid(MediaMessageDataPayload mediaMessage, long maxLength, Set<String> supportedMediaTypes) {
        if (StringUtils.isBlank(mediaMessage.getLink())) {
            return invalid("Message link is blank");
        }

        try {
            URL url = new URL(mediaMessage.getLink());

            Map<String, String> metadata = remoteFileDownloader.getFileMetadata(url).block();

            if (metadata == null || metadata.isEmpty()) {
                return invalid("Failed to get headers for url: " + mediaMessage.getLink());
            }

            if (!metadata.containsKey(HttpHeaders.CONTENT_LENGTH)) {
                return invalid("Content length not found: " + url);
            }

            if (Long.parseLong(metadata.get(HttpHeaders.CONTENT_LENGTH)) > maxLength) {
                return invalid("Media is too large! Maximum size is: " + maxLength
                        + ". Current size: " + metadata.get(HttpHeaders.CONTENT_LENGTH));
            }

            if (!supportedMediaTypes.isEmpty()) {
                if (!metadata.containsKey(HttpHeaders.CONTENT_TYPE)) {
                    return invalid("Content type not found: " + url);
                }

                if (!supportedMediaTypes.contains(metadata.get(HttpHeaders.CONTENT_TYPE))) {
                    return invalid("Invalid content type! "
                            + "Actual: " + metadata.get(HttpHeaders.CONTENT_TYPE) + ". "
                            + "Excepted: " + supportedMediaTypes);
                }
            }

        } catch (MalformedURLException e) {
            return invalid("Invalid URL format: " + mediaMessage.getLink());
        } catch (Exception e) {
            log.error("Failed to get headers", e);
            return invalid("Failed to get headers for url: " + mediaMessage.getLink());
        }

        return valid();
    }

}
