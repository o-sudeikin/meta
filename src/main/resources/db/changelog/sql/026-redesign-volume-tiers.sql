-- liquibase formatted sql

-- changeset vitalii.prozapas:026-1 stripComments:true
-- comment: drop old volume_tier_price table and indexes
ALTER TABLE volume_tier_price
    DROP FOREIGN KEY fk_volume_tier_price_pricing;
DROP INDEX idx_volume_tier_price_pricing_id on volume_tier_price;
DROP INDEX idx_volume_tier_price_category ON volume_tier_price;
DROP INDEX uk_volume_tier_price_pricing_category ON volume_tier_price;
DROP TABLE volume_tier_price;

-- changeset vitalii.prozapas:026-2 stripComments:true
-- comment: create pricing_tier_range table
CREATE TABLE IF NOT EXISTS pricing_tier_range
(
    id            bigint primary key auto_increment not null,
    name          varchar(255)                      not null,
    calling_code  int                               not null,
    lower         bigint                            not null,
    upper         bigint,
    use_upper_max bit(1)                            not null default 0,
    category      varchar(255)                      not null,
    tier_type     varchar(255)                      not null,
    valid_from    timestamp                          not null,
    valid_to      timestamp,
    constraint UK_pricing_tier_range_country unique (calling_code, category, lower, upper)
);
--rollback drop table pricing_tier_range;


-- changeset vitalii.prozapas:026-3 stripComments:true
-- comment: create new pricing_tier table
CREATE TABLE IF NOT EXISTS pricing_tier
(
    id         bigint primary key auto_increment not null,
    pricing_id bigint                            not null,
    price      decimal(19, 4)                    not null,
    updated_at TIMESTAMP                         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT FK_pricing_tier_pricing FOREIGN KEY (pricing_id) REFERENCES pricing (id)
);
--rollback drop table pricing_tier;


-- changeset vitalii.prozapas:026-4 stripComments:true
-- comment: connect pricing_tier to the pricing_tier_range as many-to-many
CREATE TABLE IF NOT EXISTS pricing_tier_has_range
(
    range_id bigint not null,
    tier_id  bigint not null,
    primary key (range_id, tier_id),
    constraint FK_pricing_tier_has_range_range foreign key (range_id) references pricing_tier_range (id),
    constraint FK_pricing_tier_has_range_tier foreign key (tier_id) references pricing_tier (id)
)
