package com.telxira.smsportal.meta.expose.typed;


import com.telxira.smsportal.meta.expose.MetaMessageHistoryDto.MessageHistoryContentDto;
import com.telxira.smsportal.meta.inbound.rest.model.WhatsAppWebhookPayload.Entry.Change.Value.Interactive.ButtonReply;
import com.telxira.smsportal.meta.inbound.rest.model.WhatsAppWebhookPayload.Entry.Change.Value.Interactive.ListReply;
import lombok.Builder;


@Builder
public record WhatsAppInteractiveIncomingMessageHistoryContentDto(
        String type,
        ListReply listReply,
        ButtonReply buttonReply
) implements MessageHistoryContentDto {
    // empty by design
}
