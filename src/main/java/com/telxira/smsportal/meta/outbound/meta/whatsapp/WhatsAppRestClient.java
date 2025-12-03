package com.telxira.smsportal.meta.outbound.meta.whatsapp;

import com.telxira.smsportal.meta.outbound.meta.messenger.model.MessengerBusinessProfileData;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.MessengerBusinessUpdateProfileResponse;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.*;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.*;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactivefeign.spring.config.ReactiveFeignClient;
import reactor.core.publisher.Mono;


@ReactiveFeignClient(
        name = "whatsApp",
        url = "${whatsapp.api.url}",
        configuration = WhatsAppRestClientConfig.class
)
public interface WhatsAppRestClient {

    @PostMapping(
            path = "/{fromPhoneNumberId}/messages",
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    Mono<SendMessageResponse> sendMessage(
            @RequestHeader("Authorization") String authorization,
            @PathVariable String fromPhoneNumberId,
            @RequestBody MessageRequest request
    );

    @GetMapping(
            path = "/{whatsAppBusinessAccountId}/message_templates",
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    Mono<MessageTemplateResponse> getMessageTemplates(
            @RequestHeader("Authorization") String authorization,
            @PathVariable String whatsAppBusinessAccountId,
            @RequestParam String fields,
            @RequestParam int limit,
            @RequestParam(value = "after", required = false) String afterCursor
    );

    @PostMapping(
            path = "/{whatsAppBusinessAccountId}/message_templates",
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    Mono<SendTemplateResponse> registerTemplate(
            @RequestHeader("Authorization") String authorization,
            @PathVariable String whatsAppBusinessAccountId,
            @RequestBody MessageTemplateRegistrationRequest messageTemplate
    );

    @PostMapping(
            path = "/{whatsAppMessageTemplateId}",
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    Mono<UpdateTemplateResponse> updateTemplate(
            @RequestHeader("Authorization") String authorization,
            @PathVariable String whatsAppMessageTemplateId,
            @RequestBody MessageTemplateUpdateRequest messageTemplate
    );

    @DeleteMapping(
            path = "/{whatsAppBusinessAccountId}/message_templates",
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    Mono<DeleteTemplateResponse> deleteTemplate(
            @RequestHeader("Authorization") String authorization,
            @PathVariable String whatsAppBusinessAccountId,
            @RequestParam String name,
            @RequestParam("hsm_id") String hsmId
    );

    @GetMapping(
            path = "/{mediaId}",
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    Mono<MediaInfo> getMediaInfo(
            @RequestHeader("Authorization") String authorization,
            @RequestParam("phone_number_id") String fromPhoneNumberId,
            @PathVariable String mediaId
    );

    @PostMapping(
            path = "/{fromPhoneNumberId}/whatsapp_business_profile",
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    Mono<WhatsAppBusinessProfileUpdateResponse> updateBusinessProfile(
            @RequestHeader("Authorization") String authorization,
            @PathVariable String fromPhoneNumberId,
            @RequestBody BusinessProfileRequest request
    );

    @GetMapping(
            path = "/{fromPhoneNumberId}/whatsapp_business_profile",
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    Mono<WhatsAppBusinessProfileResponse> getBusinessProfile(
            @RequestHeader("Authorization") String authorization,
            @PathVariable String fromPhoneNumberId,
            @RequestParam String fields
    );

    @PostMapping("/{appid}/uploads")
    Mono<WhatsAppMediaFile.CreateSession.Response> createSession(
            @PathVariable("appid")
            String applicationId,
            @RequestParam("file_length")
            long fileLength,
            @Pattern(regexp = "application/pdf|image/jpeg|image/jpg|image/png|video/mp4")
            @RequestParam("file_type")
            String fileType,
            @RequestParam("access_token")
            String accessToken
    );

    @GetMapping(
            path = "/{pageId}",
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    Mono<MessengerBusinessProfileData> getPageDetails(
            @PathVariable("pageId") String pageId,
            @RequestHeader("Authorization") String authorization,
            @RequestParam String fields
    );

    @PostMapping(
            path = "/{pageId}",
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    Mono<MessengerBusinessUpdateProfileResponse> updatePageDetails(
            @PathVariable String pageId,
            @RequestHeader("Authorization") String authorization,
            @RequestBody MessengerBusinessProfileData request
    );
}
