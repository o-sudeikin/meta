package com.telxira.smsportal.embeddedsignup.adapters.outbound;

import com.telxira.smsportal.embeddedsignup.dto.*;
import org.springframework.web.bind.annotation.*;
import reactivefeign.spring.config.ReactiveFeignClient;
import reactor.core.publisher.Mono;

@ReactiveFeignClient(
        name = "whatsAppSignup",
        url = "${whatsapp.api.url}",
        configuration = WhatsAppSignupClientConfig.class)
public interface WhatsAppSignupClient {

    // https://developers.facebook.com/docs/graph-api/reference/whats-app-business-account
    @GetMapping("/{wabaId}")
    Mono<WabaInfoResponse> getWaba(
            @PathVariable("wabaId") String wabaId,
            @RequestHeader("Authorization") String authorization
    );

    // https://developers.facebook.com/docs/whatsapp/business-management-api/manage-phone-numbers#---------------------------------2
    @GetMapping("/{phoneNumberId}")
    Mono<PhoneNumberResponse> getPhoneNumber(
            @PathVariable("phoneNumberId") String phoneNumberId,
            @RequestHeader("Authorization") String authorization)
    ;

    // https://developers.facebook.com/docs/whatsapp/embedded-signup/onboarding-customers-as-a-solution-partner
    @GetMapping("/oauth/access_token")
    Mono<ExchangeTokenResponse> exchangeAuthCode(
            @RequestParam("client_id") String clientId,
            @RequestParam("client_secret") String clientSecret,
            @RequestParam("code") String code
    );

    // https://developers.facebook.com/docs/whatsapp/embedded-signup/webhooks/?translation
    @PostMapping("/{wabaId}/subscribed_apps")
    Mono<String> subscribeApp(@PathVariable("wabaId") String wabaId,
                              @RequestHeader("Authorization") String authorization);

    @PostMapping("/{phoneNumberId}/register")
    Mono<String> registerPhoneNumber(@PathVariable("phoneNumberId") String phoneNumberId,
                                     @RequestHeader("Authorization") String authorization,
                                     @RequestBody RegisterPhoneRequest body);

    @PostMapping("/{wabaId}/assigned_users")
    Mono<String> assignUserToWaba(@PathVariable("wabaId") String wabaId,
                                  @RequestHeader("Authorization") String serviceAccessToken,
                                  @RequestBody AssignUserRequest body);

    @PostMapping("/{creditLineId}/whatsapp_credit_sharing_and_attach")
    Mono<String> shareCreditLine(@PathVariable("creditLineId") String creditLineId,
                                 @RequestParam("waba_currency") String currency,
                                 @RequestParam("waba_id") String wabaId,
                                 @RequestHeader("Authorization") String serviceAccessToken);
}
