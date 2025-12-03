package com.telxira.smsportal.meta.core.usecase;


import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.WhatsAppClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@RequiredArgsConstructor
public class UpdateMessengerBusinessProfileUseCase {

    private final WhatsAppClient client;
    private final MetaAccountRepository accountRepository;

//    public Mono<MessengerBusinessProfileData> getMessengerBusinessProfile(UUID accountExternalId) {
//        Optional<MetaAccount> foundAccount = accountRepository.findByExternalId(accountExternalId);
//        if (foundAccount.isEmpty()) {
//            log.error("Cannot find account with given ID: {}", accountExternalId);
//            return Mono.empty();
//        }
//        MetaAccount account = foundAccount.get();
//        MessengerBusinessProfileRequest getRequest = MessengerBusinessProfileRequest.builder()
//                .accessToken(account.accessToken())
//                .pageId(account.metaAppId())
//                .build();
//        return client.getPageDetails(getRequest);
//    }

//    public Mono<MessengerBusinessUpdateProfileResponse> updateMessengerBusinessProfile(UUID accountExternalId, MessengerBusinessProfileRequestDto request) {
//        Optional<MetaAccount> foundAccount = accountRepository.findByExternalId(accountExternalId);
//        if (foundAccount.isEmpty()) {
//            log.error("Cannot find account with given ID: {}", accountExternalId);
//            return Mono.empty();
//        }
//        MetaAccount account = foundAccount.get();
//        MessengerBusinessProfileUpdateRequest build = MessengerBusinessProfileUpdateRequest.
//                builder()
//                .pageId(account.metaAppId())
//                .accessToken(account.accessToken())
//                .messengerBusinessProfileData(MessengerBusinessProfileData.builder()
//                        .bio(request.bio())
//                        .email(request.email())
//                        .about(request.about())
//                        .website(request.website())
//                        .attire(request.attire())
//                        .hours(request.hours())
//                        .location(request.location())
//                        .build())
//                .build();
//        return client.updatePageDetails(build);
//    }
}
