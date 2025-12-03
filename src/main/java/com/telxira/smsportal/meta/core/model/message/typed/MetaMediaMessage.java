package com.telxira.smsportal.meta.core.model.message.typed;

import jakarta.persistence.Entity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Accessors(fluent = true)
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@Entity
public abstract class MetaMediaMessage extends WithMediaAttachmentMetaMessage {

    private String mediaId;
    private String originUrl;
    private String link;
    private String caption;

    private String mimeType;
    private Long fileSize;


}
