package com.telxira.smsportal.meta.core;

import com.telxira.smsportal.meta.core.require.*;
import com.telxira.smsportal.meta.core.usecase.*;
import com.telxira.smsportal.meta.core.usecase.AcceptMessageUseCase.MessageChecker;
import com.telxira.smsportal.meta.core.usecase.tenancy.MetaTargetUseCase;
import com.telxira.smsportal.meta.core.usecase.tenancy.MetaTenantUseCase;
import com.telxira.smsportal.meta.outbound.messaging.FallbackStatusEventPublisher;
import com.telxira.smsportal.meta.outbound.meta.messenger.MessengerClient;
import com.telxira.smsportal.meta.outbound.meta.messenger.instagram.InstagramClient;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.WhatsAppClient;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.WhatsAppTemplateClient;
import com.telxira.smsportal.meta.outbound.persistence.MetaPhoneNumberEntityRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
class CoreConfig {

    @Bean
    public ScheduleMessageUseCase scheduleMessageUseCase(
            MetaTargetUseCase targetUseCase,
            MetaMessageRepository messageRepository,
            ApplicationEventPublisher publisher
    ) {
        return new ScheduleMessageUseCase(targetUseCase, messageRepository, publisher);
    }

    @Bean
    public SendMessageUseCase sendMessageUseCase(
            List<SendWhatsAppMessageRequestBuilder> whatsAppBuilders,
            WhatsAppClient whatsAppClient,
            List<SendMessengerOrInstagramMessageRequestBuilder> messengerBuilders,
            MessengerClient messengerClient,
            InstagramClient instagramClient,
            MetaAccountRepository metaAccountRepository,
            BannedCountryRepository bannedCountryRepository,
            ActivePricingRepository activePricingRepository) {
        return new SendMessageUseCase(
                whatsAppBuilders,
                whatsAppClient,
                messengerBuilders,
                messengerClient,
                instagramClient,
                metaAccountRepository,
                activePricingRepository,
                bannedCountryRepository);
    }

    @Bean
    public RegisterMessageStatusUseCase registerMessageStatusUseCase(
            MetaMessageRepository messageRepository,
            MetaMessageStatusRepository statusRepository
    ) {
        return new RegisterMessageStatusUseCase(messageRepository, statusRepository);
    }

    @Bean
    public ReceiveMessageUseCase receiveMessageUseCase(
            MetaTargetUseCase targetUseCase,
            TrackingDataResolvingUseCase trackingDataResolver,
            MetaMessageRepository messageRepository,
            List<ReceiveMessageUseCase.ChannelMediaReceiver> mediaReceivers
    ) {
        return new ReceiveMessageUseCase(
                targetUseCase, trackingDataResolver, messageRepository, mediaReceivers
        );
    }

    @Bean
    public RegisterTemplateInWhatsAppUseCase registerTemplateUseCase(WhatsAppTemplateClient whatsAppTemplateClient) {
        return new RegisterTemplateInWhatsAppUseCase(whatsAppTemplateClient);
    }

    @Bean
    public ScheduleMarkMessageAsReadUseCase scheduleMarkMessageAsReadUseCase(
            MetaMessageRepository messageRepository,
            MetaMessageStatusRepository statusRepository,
            ApplicationEventPublisher publisher
    ) {
        return new ScheduleMarkMessageAsReadUseCase(messageRepository, statusRepository, publisher);
    }

    @Bean
    public MarkMessageAsReadUseCase markMessageAsReadUseCase(
            WhatsAppClient whatsAppClient,
            MessengerClient messengerClient
    ) {
        return new MarkMessageAsReadUseCase(whatsAppClient, messengerClient);
    }

    @Bean
    public ConfirmMarkMessageAsReadUseCase confirmMarkMessageAsReadUseCase(
            MetaMessageStatusRepository statusRepository,
            UpdateRecentStatusUseCase updater
    ) {
        return new ConfirmMarkMessageAsReadUseCase(statusRepository, updater);
    }

    @Bean
    public GetMessageHistoryUseCase getMessageHistoryUseCase(
            MetaTargetRepository targetRepository,
            MetaMessageRepository messageRepository
    ) {
        return new GetMessageHistoryUseCase(targetRepository, messageRepository);
    }
    @Bean
    public GetMessageHistoryWithCampaignUseCase getMessageHistoryWithCampaignUseCase(
            MetaTargetRepository targetRepository,
            ContactCampaignInfoPullService contactCampaignInfoPullService
    ) {
        return new GetMessageHistoryWithCampaignUseCase(targetRepository, contactCampaignInfoPullService);
    }

    @Bean
    public UpdateRecentStatusUseCase updateRecentStatusUseCase(
            MetaMessageStatusRepository statusRepository,
            MetaMessageRepository messageRepository
    ) {
        return new UpdateRecentStatusUseCase(statusRepository, messageRepository);
    }

    @Bean
    public DeleteMessageUseCase deleteMessageUseCase(
            MetaMessageRepository messageRepository,
            ApplicationEventPublisher publisher
    ) {
        return new DeleteMessageUseCase(messageRepository, publisher);
    }

    @Bean
    public UpdateMessengerBusinessProfileUseCase updateMessengerBusinessProfileUseCase(
            WhatsAppClient whatsAppClient,
            MetaAccountRepository accountRepository
    ) {
        return new UpdateMessengerBusinessProfileUseCase(whatsAppClient, accountRepository);
    }

    @Bean
    public CountConversationsUseCase countConversationsUseCase(
            MetaMessageRepository messageRepository,
            MetaAccountRepository accountRepository
    ) {
        return new CountConversationsUseCase(messageRepository, accountRepository);
    }

    @Bean
    public CountMessagesUseCase countMessagesUseCase(
            MetaMessageRepository messageRepository
    ) {
        return new CountMessagesUseCase(messageRepository);
    }

    @Bean
    public NormalizePhoneNumberUseCase normalizePhoneNumberUseCase() {
        return new NormalizePhoneNumberUseCase();
    }

    @Bean
    public AcceptMessageUseCase acceptMessageUseCase(
            MetaPhoneNumberEntityRepository metaPhoneNumberEntityRepository,
            List<MessageChecker> messageCheckers
    ) {
        return new AcceptMessageUseCase(metaPhoneNumberEntityRepository, messageCheckers);
    }

    @Bean
    public DestinationFilteringCheckUseCase blacklistCheckUseCase(MetaDestinationFilterRepository destinationFilterRepository) {
        return new DestinationFilteringCheckUseCase(destinationFilterRepository);
    }

    @Bean
    public CreditCheckUseCase creditCheckUseCase() {
        return new CreditCheckUseCase();
    }

    @Bean
    public PricingCheckUseCase pricingCheckUseCase(
            MetaAccountRepository metaAccountRepository,
            ActivePricingRepository activePricingRepository,
            BannedCountryRepository bannedCountryRepository) {
        return new PricingCheckUseCase(metaAccountRepository, activePricingRepository, bannedCountryRepository);
    }

    @Bean
    public MetaTenantUseCase whatsAppTenantUseCase(MetaTenantRepository metaTenantRepository) {
        return new MetaTenantUseCase(metaTenantRepository);
    }

    @Bean
    public MetaTargetUseCase whatsAppTargetUseCase(MetaTargetRepository metaTargetRepository,
                                                   ApplicationEventPublisher eventPublisher) {
        return new MetaTargetUseCase(metaTargetRepository, eventPublisher);
    }

    @Bean
    public EnableDisableAccountCheckUseCase enableDisableAccountCheckUseCase() {
        return new EnableDisableAccountCheckUseCase();
    }

    @Bean
    public ToggleEnableDisableAccountUseCase toggleEnableDisableAccountUseCase(MetaAccountRepository accountRepository) {
        return new ToggleEnableDisableAccountUseCase(accountRepository);
    }

    @Bean
    public SendMessageStatusUseCase sendMessageStatusUseCase(
            MessagingSystem messagingSystem,
            @Value("${whatsapp.rabbitmq.queues.get-status.routing-key}") String getStatusQueueRoutingKey,
            FallbackStatusEventPublisher statusEventPublisher
    ) {
        return new SendMessageStatusUseCase(
                messagingSystem, getStatusQueueRoutingKey, statusEventPublisher
        );
    }

    @Bean
    public TrackingDataResolvingUseCase trackingDataResolvingUseCase(MetaMessageRepository messageRepository) {
        return new TrackingDataResolvingUseCase(messageRepository);
    }

    @Bean
    public CountMessageStatusUseCase countMessageStatusUseCase(MetaMessageRepository metaMessageRepository) {
        return new CountMessageStatusUseCase(metaMessageRepository);
    }
}
