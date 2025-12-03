package com.telxira.smsportal.meta.outbound.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.core.require.ChannelMessageValidator;
import com.telxira.smsportal.meta.core.require.MessagingSystem;
import com.telxira.smsportal.meta.core.require.MetaMessageBuilder;
import com.telxira.smsportal.meta.core.usecase.*;
import com.telxira.smsportal.meta.inbound.messaging.MetaMessageConsumer;
import com.telxira.smsportal.meta.outbound.persistence.MetaPhoneNumberEntityRepository;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.amqp.RabbitRetryTemplateCustomizer;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.policy.SimpleRetryPolicy;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

@Slf4j
@EnableConfigurationProperties({QueuesConfig.class})
@EnableRabbit
@Configuration
public class AMQPConfig {

    private static final String META_DEAD_LETTER_EXCHANGE_NAME = "whatsapp.dead.letter.ex";
    private static final String META_DEAD_LETTER_QUEUE_NAME = "whatsapp.dead.letter.queue";
    private static final String META_DEAD_LETTER_ROUTING_KEY = "deadLetter";

    private final QueuesConfig queuesConfig;
    private final AmqpAdmin amqpAdmin;

    private final String appTimeZone;
    private final String exchangeName;
    private final String messageStatusQueueRoutingKey;
    private final String receivedMessageQueueRoutingKey;
    private final String coreEventsQueueRoutingKey;

    public AMQPConfig(
            QueuesConfig queuesConfig,
            AmqpAdmin amqpAdmin,
            @Value("${whatsapp.time-zone}") String appTimeZone,
            @Value("${whatsapp.rabbitmq.exchange.name}") String exchangeName,
            @Value("${whatsapp.rabbitmq.queues.get-status.routing-key}") String messageStatusQueueRoutingKey,
            @Value("${whatsapp.rabbitmq.queues.receive-message.routing-key}") String receivedMessageQueueRoutingKey,
            @Value("${whatsapp.rabbitmq.queues.core-events.routing-key}") String coreEventsQueueRoutingKey
    ) {
        this.queuesConfig = queuesConfig;
        this.amqpAdmin = amqpAdmin;
        this.appTimeZone = appTimeZone;
        this.exchangeName = exchangeName;
        this.messageStatusQueueRoutingKey = messageStatusQueueRoutingKey;
        this.receivedMessageQueueRoutingKey = receivedMessageQueueRoutingKey;
        this.coreEventsQueueRoutingKey = coreEventsQueueRoutingKey;
    }

    public static final String MAIN_EXCHANGE_KEY = "main";
    public static final String STATUS_EXCHANGE_KEY = "get-status-fanout";
    public static final String NEW_MSG_EXCHANGE_KEY = "receive-message-fanout";
    public static final String CORE_EVENTS_EXCHANGE_KEY = "core-events-fanout";

    @PostConstruct
    public void setupQueuesAndBindings() {

        log.info("Attempting to create rabbitMQ exchanges, queues and bindings");
        Exchange ex = ExchangeBuilder.directExchange(exchangeName)
                .durable(true)
                .build();
        amqpAdmin.declareExchange(ex);

        Exchange statusFanoutEx = ExchangeBuilder.fanoutExchange(exchangeName + ".get.status.fanout")
                .durable(true)
                .build();
        amqpAdmin.declareExchange(statusFanoutEx);

        Exchange newMessageFanoutEx = ExchangeBuilder.fanoutExchange(exchangeName + ".receive.message.fanout")
                .durable(true)
                .build();
        amqpAdmin.declareExchange(newMessageFanoutEx);

        Exchange coreEventsFanoutEx = ExchangeBuilder.fanoutExchange(exchangeName + ".core.events.fanout")
                .durable(true)
                .build();
        amqpAdmin.declareExchange(coreEventsFanoutEx);

        Exchange deadletterExchange = ExchangeBuilder.directExchange(META_DEAD_LETTER_EXCHANGE_NAME)
                .durable(true)
                .build();
        amqpAdmin.declareExchange(deadletterExchange);

        Queue deadletterQueue = QueueBuilder.durable(META_DEAD_LETTER_QUEUE_NAME).build();
        amqpAdmin.declareQueue(deadletterQueue);

        Binding deadletterBinding = BindingBuilder.bind(deadletterQueue)
                .to(deadletterExchange)
                .with(META_DEAD_LETTER_ROUTING_KEY)
                .noargs();
        amqpAdmin.declareBinding(deadletterBinding);

        Map<String, Exchange> exchanges = Map.of(
                MAIN_EXCHANGE_KEY, ex,
                STATUS_EXCHANGE_KEY, statusFanoutEx,
                NEW_MSG_EXCHANGE_KEY, newMessageFanoutEx,
                CORE_EVENTS_EXCHANGE_KEY, coreEventsFanoutEx
        );

        amqpAdmin.declareBinding(BindingBuilder.bind(statusFanoutEx).to(ex).with(messageStatusQueueRoutingKey).noargs());
        amqpAdmin.declareBinding(BindingBuilder.bind(newMessageFanoutEx).to(ex).with(receivedMessageQueueRoutingKey).noargs());
        amqpAdmin.declareBinding(BindingBuilder.bind(coreEventsFanoutEx).to(ex).with(coreEventsQueueRoutingKey).noargs());

        queuesConfig.getQueues()
                .forEach((key, queueConfig) -> {
                    if (Boolean.TRUE.equals(queueConfig.getAutoCreate())) {
                        QueueBuilder queueBuilder =
                            QueueBuilder.durable(queueConfig.getName())
                                .withArgument("x-dead-letter-exchange", META_DEAD_LETTER_EXCHANGE_NAME)
                                .withArgument("x-dead-letter-routing-key", META_DEAD_LETTER_ROUTING_KEY);

                        Queue queue = queueBuilder.build();

                        amqpAdmin.declareQueue(queue);

                        Binding bind = BindingBuilder.bind(queue)
                                .to(exchanges.get(queueConfig.getBind()))
                                .with(queueConfig.getRoutingKey())
                                .noargs();

                        amqpAdmin.declareBinding(bind);
                    } else {
                        log.debug("Will not create {} queue as it is not marked for automatic creation and binding.", queueConfig.getName());
                    }
                });
    }

    @Bean
    public RabbitRetryTemplateCustomizer customizeRetryPolicy(
            @Value("${spring.rabbitmq.listener.simple.retry.max-attempts}") int maxAttempts
    ) {
        SimpleRetryPolicy policy = new SimpleRetryPolicy(maxAttempts, Map.of(AmqpRejectAndDontRequeueException.class, false), true, true);
        return (target, retryTemplate) -> retryTemplate.setRetryPolicy(policy);
    }

    @Bean
    public Supplier<String> messageIdSupplier() {
        return () -> UUID.randomUUID().toString();
    }

    @Bean
    public Supplier<Instant> currentDateTimeSupplier() {
        return () -> Instant.now().truncatedTo(ChronoUnit.MILLIS).atZone(ZoneId.of(appTimeZone)).toInstant();
    }

    /**
     * For the converter setting setAlwaysConvertToInferredType is necessary in order to
     * correct work of listener with CloudEvent. If not set, objectMapper tries to
     * instantiate i.e. CloudEventV1 and fails.
     */
    @Bean
    public MessageConverter messageConverter(ObjectMapper objectMapper) {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter(objectMapper);
        converter.setAlwaysConvertToInferredType(true);
        return converter;
    }

    @Bean
    public MessagingSystem messagingSystem(
            AmqpTemplate template,
            ObjectMapper objectMapper,
            Supplier<Instant> currentTimeSupplier,
            Supplier<String> messageIdSupplier
    ) {
        ZoneOffset offset = ZoneId.of(appTimeZone).getRules().getOffset(currentTimeSupplier.get());
        return new MetaMessagePublisher(template, objectMapper, currentTimeSupplier, messageIdSupplier, exchangeName, offset);
    }

    @Bean
    public MetaMessageConsumer metaMessageConsumer(
            MessagingSystem messagingSystem,
            AcceptMessageUseCase acceptor,
            ScheduleMessageUseCase messageScheduler,
            ScheduleMarkMessageAsReadUseCase statusScheduler,
            List<MetaMessageBuilder> builders,
            NormalizePhoneNumberUseCase normalizer,
            SendMessageStatusUseCase statusSender,
            MetaPhoneNumberEntityRepository metaPhoneNumberEntityRepository,
            List<ChannelMessageValidator> messageValidators,
            SaveRejectedMessageUseCase saveFailedMessageUseCase
    ) {
        return new MetaMessageConsumer(
                messagingSystem, acceptor, messageScheduler, statusScheduler, builders,
                normalizer, statusSender, metaPhoneNumberEntityRepository, messageValidators,
                saveFailedMessageUseCase
        );
    }
}
