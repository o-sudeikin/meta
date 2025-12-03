//package com.telxira.smsportal.pricing.core.model;
//
//import com.fasterxml.jackson.annotation.JsonFormat;
//import com.fasterxml.jackson.annotation.JsonIgnore;
//import jakarta.persistence.*;
//import lombok.*;
//import org.springframework.data.annotation.CreatedDate;
//import org.springframework.data.annotation.LastModifiedDate;
//import org.springframework.data.jpa.domain.support.AuditingEntityListener;
//
//import java.math.BigDecimal;
//import java.time.Instant;
//
//@Data
//@Builder
//@NoArgsConstructor
//@AllArgsConstructor
//@Entity
//@Table(name = "volume_tier_price")
//@EntityListeners(AuditingEntityListener.class)
//public class VolumeTierPrice {
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @ManyToOne
//    @JoinColumn(name = "pricing_id")
//    @ToString.Exclude
//    @EqualsAndHashCode.Exclude
//    @JsonIgnore
//    private Pricing pricing;
//
//    @Column(name = "category")
//    @Enumerated(EnumType.STRING)
//    private PriceCategory category;
//
//    @Column(name = "tier1_price")
//    private BigDecimal tier1Price;
//
//    @Column(name = "tier2_price")
//    private BigDecimal tier2Price;
//
//    @Column(name = "tier3_price")
//    private BigDecimal tier3Price;
//
//    @Column(name = "tier4_price")
//    private BigDecimal tier4Price;
//
//    @Column(name = "tier5_price")
//    private BigDecimal tier5Price;
//
//    @CreatedDate
//    @Column(name = "created_at")
//    private Instant createdAt;
//
//    @LastModifiedDate
//    @Column(name = "updated_at")
//    private Instant updatedAt;
//
//    @JsonFormat(shape = JsonFormat.Shape.STRING)
//    public enum PriceCategory {
//        UTILITY,
//        AUTHENTICATION,
//        AUTHENTICATION_INTERNATIONAL
//    }
//}