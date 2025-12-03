package com.telxira.smsportal.meta.core.model.message;

import com.telxira.smsportal.meta.expose.StatusType;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

import static jakarta.persistence.EnumType.STRING;

@Accessors(fluent = true, chain = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@EntityListeners(AuditingEntityListener.class)
@Entity
public class MetaMessageStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne
    private MetaMessage message;

    @NotNull
    @Enumerated(STRING)
    private StatusType messageStatus;

    private String details;

    private Instant statusTimestamp;

    @AttributeOverrides({
            @AttributeOverride(
                    name = "id",
                    column = @Column(name = "conversation_id")
            ),
            @AttributeOverride(
                    name = "expirationTimestamp",
                    column = @Column(name = "conversation_expiration_timestamp")
            ),
            @AttributeOverride(
                    name = "category",
                    column = @Column(name = "conversation_category")
            )
    })
    @Embedded
    @Valid
    private WhatsAppMessageConversation conversation;

    @CreatedDate
    private Instant createdAt;
    @LastModifiedDate
    private Instant updatedAt;
}
