package com.telxira.smsportal.meta.core.model.message.typed;

import com.telxira.smsportal.meta.core.model.message.MessageType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import static com.telxira.smsportal.meta.core.model.message.MessageType.VIDEO;

@SuperBuilder
@Accessors(fluent = true)
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@DiscriminatorValue("video")
@Entity
public class MetaVideoMessage extends MetaMediaMessage {

    @Override
    public MessageType messageType() {
        return VIDEO;
    }
}
