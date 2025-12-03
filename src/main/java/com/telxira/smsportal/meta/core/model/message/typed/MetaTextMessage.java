package com.telxira.smsportal.meta.core.model.message.typed;

import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import static com.telxira.smsportal.meta.core.model.message.MessageType.TEXT;

@SuperBuilder
@Accessors(fluent = true)
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@DiscriminatorValue("text")
@Entity
public class MetaTextMessage extends MetaMessage {

    @NotBlank
    private String text;

    @Override
    public MessageType messageType() {
        return TEXT;
    }
}
