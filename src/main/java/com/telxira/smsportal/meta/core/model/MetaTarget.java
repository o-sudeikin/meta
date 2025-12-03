package com.telxira.smsportal.meta.core.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.UUID;

@Accessors(fluent = true, chain = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@EntityListeners(AuditingEntityListener.class)
@Entity
@Builder
public class MetaTarget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(unique = true)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private UUID externalId;

    @NotNull
    @ManyToOne
    private MetaPhoneNumber phoneNumber;

    @AttributeOverrides({
            @AttributeOverride(
                    name = "countryCode",
                    column = @Column(name = "country_code")
            ),
            @AttributeOverride(
                    name = "destination",
                    column = @Column(name = "target_phone_number")
            )
    })
    @Embedded
    @NotNull
    @Valid
    private MetaDestination metaDestination;

    @Schema(description = "Created date", example = "2023-12-18T13:06:17.411563400Z")
    @CreatedDate
    private Instant createdAt;
    @Schema(description = "Last update date", example = "2023-12-18T13:06:17.411563400Z")
    @LastModifiedDate
    private Instant updatedAt;

    private Instant lastActivity;
    private Instant lastMessageReceivedDate;

    public String destination() {
        return metaDestination.destination();
    }

}
