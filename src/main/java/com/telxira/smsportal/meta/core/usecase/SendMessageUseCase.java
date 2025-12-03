package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.require.ActivePricingRepository;
import com.telxira.smsportal.meta.core.require.BannedCountryRepository;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.core.require.MetaMessageSender;
import com.telxira.smsportal.meta.core.require.SendMessengerOrInstagramMessageRequestBuilder;
import com.telxira.smsportal.meta.core.require.SendWhatsAppMessageRequestBuilder;
import com.telxira.smsportal.meta.outbound.meta.messenger.MessengerClient;
import com.telxira.smsportal.meta.outbound.meta.messenger.instagram.InstagramClient;
import com.telxira.smsportal.meta.outbound.meta.model.MessageResponse;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.WhatsAppClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Optional;


@Slf4j
@RequiredArgsConstructor
public class SendMessageUseCase implements MetaMessageSender {

    private final List<SendWhatsAppMessageRequestBuilder> whatsAppBuilders;
    private final WhatsAppClient whatsAppClient;

    private final List<SendMessengerOrInstagramMessageRequestBuilder> messengerOrInstagramBuilders;
    private final MessengerClient messengerClient;
    private final InstagramClient instagramClient;

    private final MetaAccountRepository metaAccountRepository;
    private final ActivePricingRepository activePricingRepository;
    private final BannedCountryRepository bannedCountryRepository;

    @Override
    public Mono<? extends MessageResponse> send(MetaMessage message) {
        if (!message.isIncomingMessage() && (isCountryBanned(message) || !hasActivePricingSetupForDestinationCountry(message))) {
            log.info(
                    "No pricing setup or destination country banned for message [{}]; message will not be sent",
                    message.id());

            return Mono.empty();
        }

        return switch (message.phoneNumber().account().channel()) {
            case WHATSAPP -> {
                Optional<SendWhatsAppMessageRequestBuilder> whatsAppBuilder = whatsAppBuilders.stream().filter(it -> it.accept(message)).findFirst();
                yield whatsAppBuilder.isPresent() ? whatsAppClient.sendMessage(whatsAppBuilder.get().buildRequest(message)) : Mono.empty();
            }
            case MESSENGER -> {
                Optional<SendMessengerOrInstagramMessageRequestBuilder> messengerBuilder = messengerOrInstagramBuilders.stream().filter(it -> it.accept(message)).findFirst();
                yield messengerBuilder.isPresent() ? messengerClient.sendMessage(messengerBuilder.get().buildRequest(message)) : Mono.empty();
            }
            case INSTAGRAM -> {
                Optional<SendMessengerOrInstagramMessageRequestBuilder> instagramBuilder = messengerOrInstagramBuilders.stream().filter(it -> it.accept(message)).findFirst();
                yield instagramBuilder.isPresent() ? instagramClient.sendMessage(instagramBuilder.get().buildRequest(message)) : Mono.empty();
            }
        };
    }

    private boolean isCountryBanned(MetaMessage message) {
        int callingCode = message.target().metaDestination().countryCode();
        String businessAccountId = metaAccountRepository.findDefaultForTenant(message.tenantExternalId())
                .map(MetaAccount::businessAccountId)
                .orElseThrow(IllegalStateException::new);

        return bannedCountryRepository.isPricingBannedForCountry(callingCode, businessAccountId);
    }

    private boolean hasActivePricingSetupForDestinationCountry(MetaMessage message) {
        int callingCode = message.target().metaDestination().countryCode();
        var businessAccountId = metaAccountRepository.findDefaultForTenant(message.tenantExternalId())
                .map(MetaAccount::businessAccountId)
                .orElseThrow(IllegalStateException::new);

        return activePricingRepository.isPricingActiveForCountry(callingCode, businessAccountId);
    }
}
