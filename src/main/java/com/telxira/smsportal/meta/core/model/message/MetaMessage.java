package com.telxira.smsportal.meta.core.model.message;

import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.expose.StatusType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.UUID;

import static com.telxira.smsportal.meta.core.model.MessageDirection.INCOMING;
import static jakarta.persistence.InheritanceType.SINGLE_TABLE;

@SuperBuilder
@Accessors(fluent = true)
@Data
@NoArgsConstructor
@Inheritance(strategy = SINGLE_TABLE)
@DiscriminatorColumn(name = "message_type", discriminatorType = DiscriminatorType.STRING)
@EntityListeners({AuditingEntityListener.class})
@Entity
@SecondaryTable(
        name = "meta_message_campaign",
        pkJoinColumns = @PrimaryKeyJoinColumn(name = "message_id")
)
public abstract class MetaMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(unique = true)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private UUID externalId;

    @NotNull
    @ManyToOne
    private MetaTarget target;

    @NotNull
    @Enumerated(EnumType.STRING)
    private MessageDirection direction;

    private String metaMessageId;

    private Instant messageTimestamp;

    private String trackingData;

    @NotNull
    @Enumerated(EnumType.STRING)
    private StatusType recentStatus;

    private String statusDetails;

    private String metaMessageContextId;

    @Column(
            name = "campaign_id",
            table = "meta_message_campaign"
    )
    private Long campaignId;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    @OneToOne(mappedBy = "metaMessage", cascade = CascadeType.ALL)
    private MetaMessageRate metaMessageRate;

    public abstract MessageType messageType();

    public MetaPhoneNumber phoneNumber() {
        return target.phoneNumber();
    }

    public UUID accountExternalId() {
        return phoneNumber().account().externalId();
    }

    public UUID tenantExternalId() {
        return phoneNumber() == null || phoneNumber().account().tenant() == null
                ? null
                : phoneNumber().account().tenant().getExternalId();
    }

    public MetaDestination metaDestination() {
        return target.metaDestination();
    }

    public String destination() {
        return metaDestination().destination();
    }

    public ChannelType channel() {
        return phoneNumber().account().channel();
    }

    public boolean isCampaignMessage() {
        return campaignId != null;
    }

    public boolean isIncomingMessage() {
        return direction() == INCOMING;
    }
}
