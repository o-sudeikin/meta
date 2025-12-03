package com.telxira.smsportal.meta.core.model.message.typed;

import com.telxira.smsportal.meta.core.model.WhatsAppTemplate;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import static com.telxira.smsportal.meta.core.model.message.MessageType.TEMPLATE_WHATSAPP;

@SuperBuilder
@Accessors(fluent = true)
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@DiscriminatorValue("template")
@Entity
public class MetaTemplateMessage extends MetaContentMessage {

    @ManyToOne
    @JoinColumn(name = "template_id")
    private WhatsAppTemplate template;

    @Override
    public MessageType messageType() {
        return TEMPLATE_WHATSAPP;
    }
}
