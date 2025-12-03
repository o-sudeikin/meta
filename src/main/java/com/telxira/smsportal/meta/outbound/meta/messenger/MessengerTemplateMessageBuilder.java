package com.telxira.smsportal.meta.outbound.meta.messenger;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MediaAttachment;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTemplateMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageBuilder;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.expose.typed.MessengerTemplateMessageData;
import com.telxira.smsportal.meta.expose.typed.template.messenger.payload.MessengerTemplateMessageDataPayload;
import com.telxira.smsportal.meta.expose.typed.template.messenger.payload.typed.MessengerTemplatePayloadElements;
import com.telxira.smsportal.meta.inbound.rest.model.MediaAttachmentType;
import com.telxira.smsportal.meta.outbound.meta.message.ExternalMediaMessageLinkBuilder;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MessengerTemplateMessageBuilder implements MetaMessageBuilder {

    private final ObjectMapper objectMapper;
    private final ExternalMediaMessageLinkBuilder linkBuilder;

    @SneakyThrows
    @Override
    public MetaMessage buildMessage(OutgoingMessageData data) {
        MessengerTemplateMessageData templateMessageData = (MessengerTemplateMessageData) data.getMessage();
        MessengerTemplateMessageDataPayload templateMessageDataPayload = templateMessageData.getPayload();
        List<MediaAttachment> attachments = getAttachment(data.getMessageId(), templateMessageDataPayload);

        return MetaTemplateMessage.builder()
                .attachments(attachments)
                .externalId(data.getMessageId())
                .template(null)
                .jsonContent(objectMapper.writeValueAsString(templateMessageDataPayload))
                .build();
    }

    private List<MediaAttachment> getAttachment(UUID messageExternalId, MessengerTemplateMessageDataPayload templateMessageDataPayload) {
        List<MediaAttachment> attachments = new ArrayList<>();
        if (templateMessageDataPayload instanceof MessengerTemplatePayloadElements payload) {
            payload.getElements().stream()
                    .filter(Objects::nonNull)
                    .forEach(mediaElement -> {
                        UUID attachmentId = UUID.randomUUID();
                        MediaAttachment attachment = MediaAttachment.builder()
                                .id(attachmentId)
                                .type(MediaAttachmentType.IMAGE)
                                .title(mediaElement.getTitle())
                                .originUrl(mediaElement.getImageUrl())
                                .link(linkBuilder.buildExternalLink(messageExternalId, attachmentId))
                                .build();
                        mediaElement.setImageUrl(attachment.link());
                        attachments.add(attachment);
                    });
        }
        return attachments;
    }

    @Override
    public boolean accept(OutgoingMessageData data) {
        return MessageType.TEMPLATE_MESSENGER.equals(data.getMessage().getType());
    }
}
