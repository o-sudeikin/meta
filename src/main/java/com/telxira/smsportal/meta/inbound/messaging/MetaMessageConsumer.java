package com.telxira.smsportal.meta.inbound.messaging;

import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.MetaMessageStatus;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTextMessage;
import com.telxira.smsportal.meta.core.require.ChannelMessageValidator;
import com.telxira.smsportal.meta.core.require.MessagingSystem;
import com.telxira.smsportal.meta.core.require.MetaMessageBuilder;
import com.telxira.smsportal.meta.core.usecase.*;
import com.telxira.smsportal.meta.expose.IncomingMessageStatusData;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.outbound.persistence.MetaPhoneNumberEntityRepository;
import io.cloudevents.CloudEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static com.telxira.smsportal.meta.core.model.MessageDirection.OUTGOING;
import static com.telxira.smsportal.meta.expose.StatusInfo.rejected;
import static com.telxira.smsportal.meta.expose.StatusType.PREPARED;
import static com.telxira.smsportal.meta.expose.StatusType.READ;

@Slf4j
@RequiredArgsConstructor
public class MetaMessageConsumer {

    private final MessagingSystem messagingSystem;
    private final AcceptMessageUseCase acceptor;
    private final ScheduleMessageUseCase messageScheduler;
    private final ScheduleMarkMessageAsReadUseCase statusScheduler;
    private final List<MetaMessageBuilder> builders;
    private final NormalizePhoneNumberUseCase normalizer;
    private final SendMessageStatusUseCase statusSender;
    private final MetaPhoneNumberEntityRepository phoneNumberEntityRepository;
    private final List<ChannelMessageValidator> messageValidators;
    private final SaveRejectedMessageUseCase saveFailedMessageUseCase;

    @RabbitListener(queues = "${whatsapp.rabbitmq.queues.send-message.name}")
    public void processMessageToSend(CloudEvent event) {
        log.info("incoming message consumer from rabbitMQ, CloudEvent event:  {}", event.toString());
        messagingSystem
                .decode(event, OutgoingMessageData.class)
                .ifPresentOrElse(request -> {
                            log.info("incoming message consumer from rabbitMQ, OutgoingMessageData message: {}", request);
                            var foundPhoneNumber = phoneNumberEntityRepository.findByExternalId(request.getPhoneNumberId());
                            if (foundPhoneNumber.isEmpty()) {
                                log.error("Cannot find phone number with given ID: {}", request.getPhoneNumberId());
                                reject("Phone number with ID=%s not found".formatted(request.getPhoneNumberId()), request, null);
                                return;
                            }

                            MetaPhoneNumber phoneNumber = foundPhoneNumber.get();
                            ChannelType channelType = phoneNumber.account().channel();

                            Optional<ChannelMessageValidator> messageValidator = messageValidators.stream()
                                    .filter(validator -> validator.channel() == channelType)
                                    .filter(validator -> validator.messageType() == request.getMessage().getType())
                                    .findFirst();

                            if (messageValidator.isEmpty()) {
                                log.error("Message Validator not found for channel [{}] and message type [{}]", channelType, request.getMessage().getType());
                                reject("Message Validator not found for channel [%s] and message type [%s]".formatted(channelType, request.getMessage().getType()), request, foundPhoneNumber.get());
                                return;
                            }

                            ChannelMessageValidator.ValidationResult validationResult = messageValidator.get().isValid(request);

                            if (!validationResult.isValid()) {
                                log.error("Invalid structure for outgoing message [{}]: [{}]", request, validationResult.description());
                                reject(validationResult.description(), request, foundPhoneNumber.get());
                                return;
                            }

                            MetaMessage message = createMetaMessage(phoneNumber, request);

                            if (message != null) {
                                var checkResult = acceptor.canProceed(request.getPhoneNumberId(), message);
                                if (checkResult.canProceed()) {
                                    try {
                                        final Optional<MetaMessage> scheduled = messageScheduler.schedule(
                                                checkResult.phoneNumberToProceedWith(), message
                                        );
                                        if (scheduled.isEmpty()) {
                                            rejectAndSave(message, "Unexpected issue while scheduling message", phoneNumber);
                                        }
                                    } catch (AmqpRejectAndDontRequeueException e) {
                                        throw e;
                                    } catch (Exception e) {
                                        log.error("Error while scheduling message: {}", e.getMessage());
                                        rejectAndSave(message, e.getMessage(), phoneNumber);
                                    }
                                } else {
                                    rejectAndSave(message, checkResult.rejectionReason(), phoneNumber);
                                }
                            } else {
                                reject("Cannot build message from given input:" + request, request, foundPhoneNumber.get());
                            }
                        },
                        () -> reject("Unrecognized message: " + event)
                );
    }

    private MetaMessage createMetaMessage(MetaPhoneNumber phoneNumber, OutgoingMessageData request) {
        Optional<MetaMessageBuilder> builder = builders.stream().filter(it -> it.accept(request)).findFirst();
        if (builder.isPresent()) {
            return builder.get().buildMessage(request)
                    .target(new MetaTarget()
                            .phoneNumber(phoneNumber)
                            .metaDestination(getDestination(phoneNumber.account().channel(), request)))
                    .direction(OUTGOING)
                    .recentStatus(PREPARED)
                    .trackingData(request.getTrackingData())
                    .campaignId(request.getCampaignId());
        } else {
            log.error("Cannot build app message from inputData: {}", request);
        }
        return null;
    }

    private MetaMessage createFailedMessage(OutgoingMessageData request) {
        return MetaTextMessage.builder()
                .externalId(request.getMessageId())
                .trackingData(request.getTrackingData())
                .build();
    }


    private MetaDestination getDestination(ChannelType channel, OutgoingMessageData request) {
        return channel == WHATSAPP
                ? normalizer.normalizePhoneNumber(request.getDestination())
                : new MetaDestination().destination(request.getDestination());
    }

    @RabbitListener(queues = "${whatsapp.rabbitmq.queues.set-status.name}")
    public void processStatusToSet(CloudEvent event) {
        final Optional<MetaMessageStatus> scheduled = messagingSystem.decode(event, IncomingMessageStatusData.class)
                .filter(input -> input.status() == READ)
                .flatMap(statusScheduler::schedule);
        if (scheduled.isEmpty()) {
            reject("Unexpected issue while setting status");
        }
    }

    private void reject(String reason) {
        reject(null, reason);
    }

    private void reject(String reason, OutgoingMessageData request, MetaPhoneNumber phoneNumber) {
        if (request.getTrackingData() == null) {
            reject(null, reason);
            return;
        }

        MetaMessage metaMessage = (phoneNumber != null)
                ? createMetaMessage(phoneNumber, request)
                : null;

        if (metaMessage == null) {
            metaMessage = createFailedMessage(request);
            log.info("Creating failed message: {} ", metaMessage);

            reject(metaMessage, reason);
        } else {
            rejectAndSave(metaMessage, reason, phoneNumber);
        }
    }

    private void rejectAndSave(MetaMessage message, String reason, MetaPhoneNumber phoneNumber) {
        saveFailedMessageUseCase.saveRejectedMessage(phoneNumber, message);
        log.info("Saving to DB rejected message: {} ", message);
        reject(message, reason);
    }

    private void reject(MetaMessage message, String reason) {
        statusSender.sendStatus(message, rejected(reason, Instant.now()));
        throw new AmqpRejectAndDontRequeueException(reason);
    }
}
