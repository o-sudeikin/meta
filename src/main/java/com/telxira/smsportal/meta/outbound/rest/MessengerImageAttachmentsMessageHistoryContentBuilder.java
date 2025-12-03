package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MediaAttachment;
import com.telxira.smsportal.meta.core.model.message.typed.MetaImageMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageHistoryContentBuilder;
import com.telxira.smsportal.meta.expose.MessengerImageAttachmentsMessageHistoryDto;
import com.telxira.smsportal.meta.expose.MessengerImageHistoryDto;
import com.telxira.smsportal.meta.expose.MetaMessageHistoryDto;
import lombok.RequiredArgsConstructor;

import java.util.List;

import static com.telxira.smsportal.meta.core.model.ChannelType.MESSENGER;
import static java.util.stream.Collectors.toList;
import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;

@RequiredArgsConstructor
public class MessengerImageAttachmentsMessageHistoryContentBuilder
        implements MetaMessageHistoryContentBuilder {

    @Override
    public MetaMessageHistoryDto.MessageHistoryContentDto buildContent(MetaMessage message) {
        List<MediaAttachment> attachments = getAttachments(message);
        return MessengerImageAttachmentsMessageHistoryDto.builder()
                .images(attachments.stream().map(attachment ->
                        MessengerImageHistoryDto.builder()
                                .mediaUrl(attachment.link())
                                .build()
                ).collect(toList()))
                .build();
    }

    @Override
    public boolean accept(MetaMessage message) {
        return message.channel() == MESSENGER
                && message instanceof MetaImageMessage
                && isNotEmpty(getAttachments(message));
    }

    private static List<MediaAttachment> getAttachments(MetaMessage message) {
        return ((MetaImageMessage) message).attachments();
    }
}
