package com.telxira.smsportal.meta.outbound;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.core.require.*;
import com.telxira.smsportal.meta.outbound.messaging.*;
import com.telxira.smsportal.meta.outbound.meta.MetaFeignExceptionHandler;
import com.telxira.smsportal.meta.outbound.meta.message.ExternalMediaMessageLinkBuilder;
import com.telxira.smsportal.meta.outbound.meta.messenger.MessengerAndInstagramClientConfig;
import com.telxira.smsportal.meta.outbound.meta.messenger.MessengerClient;
import com.telxira.smsportal.meta.outbound.meta.messenger.MessengerRestClient;
import com.telxira.smsportal.meta.outbound.meta.messenger.instagram.InstagramClient;
import com.telxira.smsportal.meta.outbound.meta.messenger.instagram.InstagramRestClient;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.request.SendMessengerOrInstagramMediaMessageRequestBuilder;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.request.SendMessengerOrInstagramTemplateMessageRequestBuilder;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.request.SendMessengerOrInstagramTextMessageRequestBuilder;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.*;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.request.SendTextMessageRequestBuilder;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.WhatsAppTemplateClient;
import com.telxira.smsportal.meta.outbound.persistence.*;
import com.telxira.smsportal.meta.outbound.rest.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

import static com.telxira.smsportal.JacksonConfig.META_OBJECT_MAPPER;

@EnableJpaAuditing
@Configuration
public class OutboundConfig {

    @Bean
    public ExternalMediaMessageLinkBuilder externalMediaMessageLinkBuilder(
            @Value("${server.public.media.base.endpoint}") String publicMediaEndpoint
    ) {
        return new ExternalMediaMessageLinkBuilder(publicMediaEndpoint);
    }

    @Bean
    public MetaTenantRepository metaTenantRepository(MetaTenantEntityRepository repository) {
        return new JpaMetaTenantEntityRepository(repository);
    }

    @Bean
    public MetaAccountRepository metaAccountRepository(MetaAccountEntityRepository repository) {
        return new JpaMetaAccountEntityRepository(repository);
    }

    @Bean
    public MetaTargetRepository metaTargetRepository(MetaTargetEntityRepository repository) {
        return new JpaMetaTargetEntityRepository(repository);
    }

    @Bean
    public MetaMessageRepository metaMessageRepository(MetaMessageEntityRepository messageRepository) {
        return new JpaMetaMessageEntityRepository(messageRepository);
    }

    @Bean
    public MetaMessageStatusRepository metaMessageStatusRepository(MetaMessageStatusEntityRepository repository) {
        return new JpaMetaMessageStatusEntityRepository(repository);
    }

    @Bean
    public MetaDestinationFilterRepository metaDestinationFilterRepository(MetaDestinationFilterEntityRepository repository) {
        return new JpaMetaDestinationFilterEntityRepository(repository);
    }

    @Bean
    public WhatsAppClient whatsAppClient(
            WhatsAppRestClient restClient,
            MetaFeignExceptionHandler feignExceptionHandler,
            WhatsAppMediaClient mediaClient,
            FileUploadClient fileUploadClient
    ) {
        return new WhatsAppClient(restClient, feignExceptionHandler, mediaClient, fileUploadClient);
    }

    @Bean
    public InstagramClient instagramClient(
            InstagramRestClient restClient,
            MetaFeignExceptionHandler feignExceptionHandler
    ) {
        return new InstagramClient(restClient, feignExceptionHandler);
    }


    @Bean
    public MessengerClient messengerClient(
            MessengerRestClient restClient,
            MetaFeignExceptionHandler feignExceptionHandler
    ) {
        return new MessengerClient(restClient, feignExceptionHandler);
    }

    @Bean
    public WhatsAppRestClientConfig.RetryConfig retryConfig() {
        return new WhatsAppRestClientConfig.RetryConfig()
                .numOfRetries(1)
                .retryIntervalMs(3000);
    }

    @Bean
    public MessengerAndInstagramClientConfig.RetryConfig messengerAndInstagramRetryConfig() {
        return new MessengerAndInstagramClientConfig.RetryConfig()
                .numOfRetries(1)
                .retryIntervalMs(120000);
    }

    @Bean
    public SendTextMessageRequestBuilder sendTextMessageRequestBuilder() {
        return new SendTextMessageRequestBuilder();
    }

    @Bean
    public SendMessengerOrInstagramTextMessageRequestBuilder sendMessengerTextMessageRequestBuilder() {
        return new SendMessengerOrInstagramTextMessageRequestBuilder();
    }

    @Bean
    public SendMessengerOrInstagramMediaMessageRequestBuilder sendMessengerImageMessageRequestBuilder() {
        return new SendMessengerOrInstagramMediaMessageRequestBuilder();
    }

    @Bean
    public SendMessengerOrInstagramTemplateMessageRequestBuilder sendMessengerTemplateMessageRequestBuilder(ObjectMapper defaultObjectMapper) {
        return new SendMessengerOrInstagramTemplateMessageRequestBuilder(defaultObjectMapper);
    }

    @Bean
    public WhatsAppMediaClient whatsAppMediaClient(WebClient.Builder webClientBuilder) {
        return new WhatsAppMediaClient(webClientBuilder);
    }

    @Bean
    public WhatsAppTemplateClient whatsAppTemplateClient(WhatsAppRestClient restClient) {
        return new WhatsAppTemplateClient(restClient);
    }

    @Bean
    public IncomingTextMessageDataPayloadBuilder incomingTextMessageDataPayloadBuilder() {
        return new IncomingTextMessageDataPayloadBuilder();
    }

    @Bean
    public FileUploadClient fileUploadClient(@Value("${whatsapp.api.url}") String baseUrl) {
        return new FileUploadClient(baseUrl);
    }

    @Bean
    public IncomingImageMessageDataPayloadBuilder incomingImageMessageDataPayloadBuilder() {
        return new IncomingImageMessageDataPayloadBuilder();
    }

    @Bean
    public IncomingInteractiveMessageDataPayloadBuilder incomingInteractiveMessageDataPayloadBuilder(ObjectMapper objectMapper) {
        return new IncomingInteractiveMessageDataPayloadBuilder(objectMapper);
    }

    @Bean
    public IncomingVideoMessageDataPayloadBuilder incomingVideoMessageDataPayloadBuilder() {
        return new IncomingVideoMessageDataPayloadBuilder();
    }

    @Bean
    public IncomingDocumentMessageDataPayloadBuilder incomingDocumentMessageDataPayloadBuilder() {
        return new IncomingDocumentMessageDataPayloadBuilder();
    }

    @Bean
    public IncomingButtonMessageDataPayloadBuilder incomingButtonMessageDataPayloadBuilder(ObjectMapper objectMapper) {
        return new IncomingButtonMessageDataPayloadBuilder(objectMapper);
    }

    @Bean
    public IncomingLocationMessageDataPayloadBuilder incomingLocationMessageDataPayloadBuilder() {
        return new IncomingLocationMessageDataPayloadBuilder();
    }

    @Bean
    public MetaMessageHistoryBuilder metaMessageHistoryBuilder(
            List<MetaMessageHistoryContentBuilder> contentBuilders
    ) {
        return new MetaMessageHistoryBuilder(contentBuilders);
    }

    @Bean
    public MetaAndSmsMessageHistoryBuilder metaAndSmsMessageHistoryBuilder(
            List<MetaMessageHistoryContentBuilder> contentBuilders) {
        return new MetaAndSmsMessageHistoryBuilder(contentBuilders);
    }

    @Bean
    public MetaTextMessageHistoryContentBuilder metaTextMessageHistoryContentBuilder() {
        return new MetaTextMessageHistoryContentBuilder();
    }

    @Bean
    public MetaImageMessageHistoryContentBuilder metaImageMessageHistoryContentBuilder() {
        return new MetaImageMessageHistoryContentBuilder();
    }

    @Bean
    public WhatsAppInteractiveOutgoingMessageHistoryContentBuilder whatsAppInteractiveOutgoingMessageHistoryContentBuilder(ObjectMapper objectMapper) {
        return new WhatsAppInteractiveOutgoingMessageHistoryContentBuilder(objectMapper);
    }

    @Bean
    public WhatsAppInteractiveIncomingMessageHistoryContentBuilder whatsAppInteractiveIncomingMessageHistoryContentBuilder(ObjectMapper objectMapper) {
        return new WhatsAppInteractiveIncomingMessageHistoryContentBuilder(objectMapper);
    }

    @Bean
    public MessengerImageAttachmentsMessageHistoryContentBuilder messengerImageAttachmentsMessageHistoryContentBuilder() {
        return new MessengerImageAttachmentsMessageHistoryContentBuilder();
    }

    @Bean
    public MetaVideoMessageHistoryContentBuilder metaVideoMessageHistoryContentBuilder() {
        return new MetaVideoMessageHistoryContentBuilder();
    }

    @Bean
    public MetaDocumentMessageHistoryContentBuilder metaDocumentMessageHistoryContentBuilder() {
        return new MetaDocumentMessageHistoryContentBuilder();
    }

    @Bean
    public WhatsAppLocationMessageHistoryContentBuilder whatsAppLocationMessageHistoryContentBuilder() {
        return new WhatsAppLocationMessageHistoryContentBuilder();
    }

    @Bean
    public MetaTemplateMessageHistoryContentBuilder metaTemplateMessageHistoryContentBuilder() {
        return new MetaTemplateMessageHistoryContentBuilder();
    }

    @Bean
    public MetaFeignExceptionHandler metaFeignExceptionHandler(
            @Qualifier(META_OBJECT_MAPPER) ObjectMapper metaObjectMapper
    ) {
        return new MetaFeignExceptionHandler(metaObjectMapper);
    }
}
