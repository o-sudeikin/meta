package com.telxira.smsportal.pricing.core.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Getter
@Setter
@Entity
@Builder
@Table(name = "pricing_tier_range")
@AllArgsConstructor
@NoArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class PricingTierRange {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name")
    private String name;

    @Embedded
    @AttributeOverride(name = "callingCode", column = @Column(name = "calling_code"))
    private Country country;

    @Column(name = "lower")
    private Long lower;
    @Column(name = "upper")
    private Long upper;
    @Column(name = "use_upper_max")
    private Boolean useUpperMax;

    @Enumerated(EnumType.STRING)
    @Column(name = "category")
    private PricingTierCategory category;

    @Enumerated(EnumType.STRING)
    @Column(name = "tier_type")
    private TierType tierType;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "validFrom", column = @Column(name = "valid_from")),
            @AttributeOverride(name = "validTo", column = @Column(name = "valid_to"))
    })
    private TiersSchedule schedule;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    public enum TierType {
        LIST, TIER;

        public static TierType defineTierType(Long lower) {
            return lower == 0 ? PricingTierRange.TierType.LIST : PricingTierRange.TierType.TIER;
        }
    }
}