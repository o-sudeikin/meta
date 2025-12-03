package com.telxira.smsportal.meta.expose.typed;


import com.telxira.smsportal.meta.expose.MetaMessageHistoryDto.MessageHistoryContentDto;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.Action;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.Body;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.Footer;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.InteractiveType;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.header.Header;
import lombok.Builder;


@Builder
public record WhatsAppInteractiveOutgoingMessageHistoryContentDto(

        Action action,
        InteractiveType type,
        Header header,
        Body body,
        Footer footer
) implements MessageHistoryContentDto {
    // empty by design
}
