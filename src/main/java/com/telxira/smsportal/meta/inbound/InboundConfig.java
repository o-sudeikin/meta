package com.telxira.smsportal.meta.inbound;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.require.MessagingSystem;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.core.require.ReceiveMessageBuilder;
import com.telxira.smsportal.meta.core.usecase.*;
import com.telxira.smsportal.meta.inbound.event.*;
import com.telxira.smsportal.meta.inbound.rest.*;
import com.telxira.smsportal.meta.inbound.rest.WebhookPayloadHandler.ChannelWebhookPayloadHandler;
import com.telxira.smsportal.meta.outbound.fileservice.FileService;
import com.telxira.smsportal.meta.outbound.fileservice.RemoteFileDownloader;
import com.telxira.smsportal.meta.outbound.messaging.IncomingMessageDataPayloadBuilder;
import com.telxira.smsportal.meta.outbound.meta.message.ExternalMediaMessageLinkBuilder;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.WhatsAppClient;
import com.telxira.smsportal.meta.outbound.persistence.MetaAccountEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaPhoneNumberEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.WhatsAppTemplateRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

import static com.telxira.smsportal.JacksonConfig.META_OBJECT_MAPPER;
import static java.util.function.Function.identity;
import static java.util.stream.Collectors.toMap;

@Configuration
public class InboundConfig {

    @Bean
    public MetaMessageSenderListener whatsAppMessageSenderListener(
            SendMessageUseCase messageSender,
            ApplicationEventPublisher publisher,
            RegisterMessageStatusUseCase register,
            UpdateRecentStatusUseCase updater,
            SendMessageStatusUseCase statusSender
    ) {
        return new MetaMessageSenderListener(
                messageSender, publisher, register, updater, statusSender
        );
    }

    @Bean
    public WebhookPayloadHandler webhookPayloadHandler(
            MetaAccountEntityRepository metaAccountEntityRepository,
            MetaPhoneNumberEntityRepository phoneNumberEntityRepository,
            @Qualifier(META_OBJECT_MAPPER) ObjectMapper metaObjectMapper,
            ApplicationEventPublisher publisher,
            List<ChannelWebhookPayloadHandler> handlers
    ) {
        return new WebhookPayloadHandler(
                phoneNumberEntityRepository, metaAccountEntityRepository, metaObjectMapper, publisher, handlers
        );
    }

    @Bean
    public WebhookVerifier webhookVerifier(MetaAccountEntityRepository metaAccountEntityRepository) {
        return new WebhookVerifier(metaAccountEntityRepository);
    }

    @Bean
    public MetaMessageStatusListener whatsAppMessageStatusListener(
            RegisterMessageStatusUseCase register,
            SendMessageStatusUseCase sender,
            ApplicationEventPublisher publisher
    ) {
        return new MetaMessageStatusListener(register, sender, publisher);
    }

    @Bean
    public MessengerMessageStatusListener oldMessengerMessageStatusListener(
            RegisterMessageStatusUseCase register,
            SendMessageStatusUseCase sender,
            ApplicationEventPublisher publisher
    ) {
        return new MessengerMessageStatusListener(register, sender, publisher);
    }

    @Bean
    public MetaMessageReceiverListener whatsAppMessageReceiverListener(
            AcceptMessageUseCase acceptor,
            ReceiveMessageUseCase receiver,
            List<IncomingMessageDataPayloadBuilder> builders,
            MessagingSystem messagingSystem,
            @Value("${whatsapp.rabbitmq.queues.receive-message.routing-key}") String receiveMessageQueueRoutingKey
    ) {
        return new MetaMessageReceiverListener(
                acceptor, receiver, builders, messagingSystem, receiveMessageQueueRoutingKey
        );
    }


    @Bean
    public RegisterTemplateUseCase whatsAppTemplateService(RegisterTemplateInWhatsAppUseCase registerTemplateInWhatsAppUseCase,
                                                           WhatsAppTemplateRepository templateRepository,
                                                           MetaAccountRepository accountRepository) {
        return new RegisterTemplateUseCase(registerTemplateInWhatsAppUseCase, templateRepository, accountRepository);
    }

    @Bean
    public MetaMessageRecentStatusListener whatsAppMessageRecentStatusListener(
            UpdateRecentStatusUseCase updater
    ) {
        return new MetaMessageRecentStatusListener(updater);
    }

    @Bean
    public ReceiveTextMessageBuilder receiveTextMessageBuilder() {
        return new ReceiveTextMessageBuilder();
    }

    @Bean
    public ReceiveButtonMessageBuilder receiveButtonMessageBuilder() {
        return new ReceiveButtonMessageBuilder();
    }

    @Bean
    public ReceiveImageMessageBuilder receiveImageMessageBuilder() {
        return new ReceiveImageMessageBuilder();
    }

    @Bean
    public ReceiveVideoMessageBuilder receiveVideoMessageBuilder() {
        return new ReceiveVideoMessageBuilder();
    }

    @Bean
    public ReceiveDocumentMessageBuilder receiveDocumentMessageBuilder() {
        return new ReceiveDocumentMessageBuilder();
    }

    @Bean
    public ReceiveLocationMessageBuilder receiveLocationMessageBuilder() {
        return new ReceiveLocationMessageBuilder();
    }

    @Bean
    public Map<MessageType, ReceiveMessageBuilder> receiveMessageBuilders(List<ReceiveMessageBuilder> builders) {
        return builders.stream().collect(toMap(ReceiveMessageBuilder::getMessageType, identity()));
    }

    @Bean
    public ReceiveInteractiveMessageBuilder receiveInteractiveMessageBuilder(ObjectMapper objectMapper) {
        return new ReceiveInteractiveMessageBuilder(objectMapper);
    }

    @Bean
    public MetaMessageMarkAsReadListener whatsAppMessageMarkAsReadListener(
            MarkMessageAsReadUseCase sender,
            ConfirmMarkMessageAsReadUseCase confirmer,
            ApplicationEventPublisher publisher
    ) {
        return new MetaMessageMarkAsReadListener(sender, confirmer, publisher);
    }

    @Bean
    public WhatsAppTemplateStatusListener whatsAppTemplateStatusListener(
            RegisterTemplateUseCase templateService
    ) {
        return new WhatsAppTemplateStatusListener(templateService);
    }

    @Bean
    public DeleteMediaFromStorageListener whatsAppDeleteMediaFromStorageListener(
            FileService fileService
    ) {
        return new DeleteMediaFromStorageListener(fileService);
    }

    @Bean
    public WhatsAppWebhookPayloadHandler whatsAppWebhookPayloadHandler(
            Map<MessageType, ReceiveMessageBuilder> builders,
            NormalizePhoneNumberUseCase normalizer,
            MetaPhoneNumberEntityRepository metaPhoneNumberEntityRepository
    ) {
        return new WhatsAppWebhookPayloadHandler(builders, normalizer, metaPhoneNumberEntityRepository);
    }

    @Bean
    public WhatsAppMediaReceiver whatsAppMediaReceiver(
            WhatsAppClient whatsAppClient,
            FileService fileService,
            ExternalMediaMessageLinkBuilder linkBuilder
    ) {
        return new WhatsAppMediaReceiver(whatsAppClient, fileService, linkBuilder);
    }

    @Bean
    public MessengerMediaReceiver messengerMediaReceiver(
            FromOriginUrlMediaReceiver fromOriginUrlMediaReceiver,
            RemoteFileDownloader fileDownloader,
            FileService fileService,
            ExternalMediaMessageLinkBuilder linkBuilder
    ) {
        return new MessengerMediaReceiver(
                fromOriginUrlMediaReceiver, fileDownloader, fileService, linkBuilder
        );
    }

    @Bean
    public InstagramMediaReceiver instagramMediaReceiver(FromOriginUrlMediaReceiver fromOriginUrlMediaReceiver) {
        return new InstagramMediaReceiver(fromOriginUrlMediaReceiver);
    }

    @Bean
    public FromOriginUrlMediaReceiver fromOriginUrlMediaReceiver(
            RemoteFileDownloader fileDownloader,
            FileService fileService,
            ExternalMediaMessageLinkBuilder linkBuilder
    ) {
        return new FromOriginUrlMediaReceiver(fileDownloader, fileService, linkBuilder);
    }

    @Bean
    public MetaTargetCreatedEventListener metaTargetCreatedEventListener(
            MessagingSystem messagingSystem,
            @Value("${whatsapp.rabbitmq.queues.core-events.routing-key}") String coreEventsQueueRoutingKey
    ) {
        return new MetaTargetCreatedEventListener(messagingSystem, coreEventsQueueRoutingKey);
    }
}
