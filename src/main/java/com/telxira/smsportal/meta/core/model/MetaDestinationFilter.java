package com.telxira.smsportal.meta.core.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.UUID;

import static jakarta.persistence.EnumType.STRING;

@Accessors(fluent = true, chain = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@EntityListeners(AuditingEntityListener.class)
@Entity
@Builder
public class MetaDestinationFilter {

    @Id
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private UUID id;

    @NotNull
    @ManyToOne
    private MetaPhoneNumber phoneNumber;

    @NotNull
    private String destination;

    @NotNull
    @Enumerated(STRING)
    private DestinationFilteringMode filteringMode;

}
