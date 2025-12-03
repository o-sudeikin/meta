package com.telxira.smsportal.meta.outbound.meta.message;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.WhatsAppTemplate;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MediaAttachment;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTemplateMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageBuilder;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.expose.typed.template.WhatsAppMessageTemplateComponent;
import com.telxira.smsportal.meta.expose.typed.template.WhatsAppTemplateMessageDataPayload;
import com.telxira.smsportal.meta.expose.typed.template.WhatsAppTemplateParameter;
import com.telxira.smsportal.meta.expose.typed.template.parameter.WhatsAppTemplateDocumentParameter;
import com.telxira.smsportal.meta.expose.typed.template.parameter.WhatsAppTemplateLinkParameter;
import com.telxira.smsportal.meta.inbound.rest.model.MediaAttachmentType;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.WhatsAppTemplateLanguageType;
import com.telxira.smsportal.meta.outbound.persistence.MetaPhoneNumberEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.WhatsAppTemplateRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WhatsAppTemplateMessageBuilder implements MetaMessageBuilder {

    private final ObjectMapper objectMapper;
    private final WhatsAppTemplateRepository templateRepository;
    private final ExternalMediaMessageLinkBuilder linkBuilder;
    private final MetaPhoneNumberEntityRepository phoneNumberEntityRepository;

    @SneakyThrows
    @Override
    public MetaMessage buildMessage(OutgoingMessageData data) {
        WhatsAppTemplateMessageDataPayload templateMessage = (WhatsAppTemplateMessageDataPayload) data.getMessage();
        List<WhatsAppMessageTemplateComponent> components = templateMessage.getComponents();
        List<MediaAttachment> attachments = getAttachment(data.getMessageId(), components);
        Optional<MetaPhoneNumber> metaPhoneNumber = phoneNumberEntityRepository.findByExternalId(data.getPhoneNumberId());
        if (metaPhoneNumber.isPresent()) {
            Optional<WhatsAppTemplate> template = templateRepository.findByNameAndLanguageTypeAndAccountBusinessAccountId(templateMessage.getName(),
                    WhatsAppTemplateLanguageType.decode(templateMessage.getLanguageCode()),
                    metaPhoneNumber.get().account().businessAccountId());
            if (template.isPresent()) {
                return MetaTemplateMessage.builder()
                        .attachments(attachments)
                        .externalId(data.getMessageId())
                        .template(template.get())
                        .jsonContent(objectMapper.writeValueAsString(components))
                        .build();
            }
            throw new EntityNotFoundException("Can't find template for account " + metaPhoneNumber.get().account().businessAccountId());
        }
        throw new EntityNotFoundException("Can't find account for phoneNumberId " + data.getPhoneNumberId());
    }

    private List<MediaAttachment> getAttachment(UUID messageExternalId, List<WhatsAppMessageTemplateComponent> components) {
        List<MediaAttachment> attachments = new ArrayList<>();
        for (WhatsAppMessageTemplateComponent component : components) {
            for (WhatsAppTemplateParameter parameter : component.getParameters()) {
                if (parameter instanceof WhatsAppTemplateLinkParameter linkParameter) {
                    UUID attachmentId = UUID.randomUUID();
                    String originUrl = linkParameter.getLink();
                    String filename = parameter instanceof WhatsAppTemplateDocumentParameter docParameter ? docParameter.getDocument().getFilename() : null;
                    MediaAttachment attachment = MediaAttachment.builder()
                            .id(attachmentId)
                            .type(MediaAttachmentType.IMAGE)
                            .title(filename)
                            .originUrl(originUrl)
                            .link(linkBuilder.buildExternalLink(messageExternalId, attachmentId))
                            .build();
                    linkParameter.setLink(attachment.link());
                    attachments.add(attachment);
                }
            }
        }
        return attachments;
    }

    @Override
    public boolean accept(OutgoingMessageData data) {
        return MessageType.TEMPLATE_WHATSAPP.equals(data.getMessage().getType());
    }
}
