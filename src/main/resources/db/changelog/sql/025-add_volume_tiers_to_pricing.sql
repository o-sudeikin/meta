-- liquibase formatted sql
-- changeset add volume tiers table:1
CREATE TABLE volume_tier_price (
                                   id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                   pricing_id BIGINT NOT NULL,
                                   category VARCHAR(30) NOT NULL,
                                   tier1_price DECIMAL(19, 4),
                                   tier2_price DECIMAL(19, 4),
                                   tier3_price DECIMAL(19, 4),
                                   tier4_price DECIMAL(19, 4),
                                   tier5_price DECIMAL(19, 4),
                                   created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                   updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                   CONSTRAINT fk_volume_tier_price_pricing FOREIGN KEY (pricing_id) REFERENCES pricing(id)
);

-- changeset author:antonsabliev:2
CREATE INDEX idx_volume_tier_price_pricing_id ON volume_tier_price(pricing_id);

-- changeset author:antonsabliev:3
CREATE INDEX idx_volume_tier_price_category ON volume_tier_price(pricing_id, category);

-- changeset author:antonsabliev:4
ALTER TABLE volume_tier_price ADD CONSTRAINT uk_volume_tier_price_pricing_category UNIQUE (pricing_id, category);
