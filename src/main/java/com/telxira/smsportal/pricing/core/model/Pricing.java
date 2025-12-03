package com.telxira.smsportal.pricing.core.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor
@EntityListeners(AuditingEntityListener.class)
@Entity
@Table(name = "pricing")
public class Pricing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Embedded
    @AttributeOverride(name = "callingCode", column = @Column(name = "calling_code"))
    private Country country;

    @Column(name = "business_account_id")
    private String businessAccountId;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "marketingPrice", column = @Column(name = "marketing_price")),
            @AttributeOverride(name = "utilityPrice", column = @Column(name = "utility_price")),
            @AttributeOverride(name = "authenticationPrice", column = @Column(name = "authentication_price")),
            @AttributeOverride(name = "authInternationalPrice", column = @Column(name = "auth_inter_price")),
            @AttributeOverride(name = "servicePrice", column = @Column(name = "service_price"))
    })
    private MessageCategoryDefaultPrice price;

    @OneToMany(mappedBy = "pricing", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @Builder.Default
    private List<PricingTier> pricingTiers = new ArrayList<>();

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "start", column = @Column(name = "start_date")),
            @AttributeOverride(name = "end", column = @Column(name = "end_date"))
    })
    private PricingSchedule schedule;

    @CreatedDate
    @Column(name = "created_at")
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "update_reason")
    private String updateReason;
}
