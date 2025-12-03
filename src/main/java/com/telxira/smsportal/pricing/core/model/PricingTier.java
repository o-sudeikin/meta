package com.telxira.smsportal.pricing.core.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Getter
@Setter
@Entity
@Builder
@Table(name = "pricing_tier")
@AllArgsConstructor
@NoArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class PricingTier {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "pricing_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JsonIgnore
    private Pricing pricing;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "pricing_tier_has_range",
            joinColumns = @JoinColumn(name = "tier_id"),
            inverseJoinColumns = @JoinColumn(name = "range_id"))
    @ToString.Exclude
    @JsonIgnore
    private List<PricingTierRange> ranges = new ArrayList<>();

    @Column(name = "price")
    private BigDecimal price;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    public void addRange(PricingTierRange range) {
        if (ranges == null) {
            ranges = new ArrayList<>();
        }
        ranges.add(range);
    }

    public Optional<PricingTierRange> getActiveRange(LocalDate currentDate) {
        return ranges.stream()
                .filter(r -> (r.getSchedule().validFrom().isBefore(currentDate)
                            || r.getSchedule().validFrom().isEqual(currentDate))
                        && (r.getSchedule().validTo() == null || r.getSchedule().validTo().isAfter(currentDate)
                            || r.getSchedule().validTo().isEqual(currentDate)))
                .findFirst();
    }
}