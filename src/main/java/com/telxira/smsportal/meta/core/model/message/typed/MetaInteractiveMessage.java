package com.telxira.smsportal.meta.core.model.message.typed;

import com.telxira.smsportal.meta.core.model.message.MessageType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import static com.telxira.smsportal.meta.core.model.message.MessageType.INTERACTIVE;

@SuperBuilder
@Accessors(fluent = true)
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@DiscriminatorValue("interactive")
@Entity
public class MetaInteractiveMessage extends MetaContentMessage {

    @Override
    public MessageType messageType() {
        return INTERACTIVE;
    }
}
