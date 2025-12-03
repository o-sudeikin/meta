package com.telxira.smsportal.meta.core.model;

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

import java.util.UUID;

import static jakarta.persistence.EnumType.STRING;

@Accessors(fluent = true, chain = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
public class MetaPhoneNumber {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne
    private MetaAccount account;

    @NotBlank
    @Column(name = "from_phone_number_id", unique = true)
    private String source;

    @NotNull
    @Column(unique = true)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private UUID externalId;

    @NotNull
    private String phoneNumber;

    @NotNull
    private String name;

    @Enumerated(STRING)
    private PhoneNumberStatus status;

    private boolean isActive;

    private String pin;

}
