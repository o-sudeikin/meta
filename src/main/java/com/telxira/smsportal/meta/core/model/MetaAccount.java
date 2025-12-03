package com.telxira.smsportal.meta.core.model;

import com.telxira.smsportal.meta.expose.tenancy.MetaAccountStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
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
public class MetaAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(unique = true)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private UUID externalId;

    @NotNull
    @Enumerated(EnumType.STRING)
    private ChannelType channel;

    private String name;

    @NotBlank
    @Column(unique = true)
    private String businessAccountId;

    @NotBlank
    private String accessToken;

    @NotNull
    @ManyToOne
    private MetaTenant tenant;

    @NotBlank
    private String metaAppId;

    @NotBlank
    private String appId;

    @NotNull
    private String webhookVerifyToken;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private DestinationFilteringMode filteringMode = DestinationFilteringMode.DEFAULT;

    private boolean isDisabled;

    @Column(name = "is_credit_line_shared")
    private Boolean isCreditLineShared;

    @Enumerated(EnumType.STRING)
    private MetaAccountStatus status;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;
}
