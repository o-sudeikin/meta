-- liquibase formatted sql
-- changeset pricing-banned-country:1

CREATE TABLE pricing_banned_country
(
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    calling_code        INT          NOT NULL,
    business_account_id VARCHAR(255) NOT NULL,
    created_at          DATETIME(6)  NOT NULL,
    updated_at          DATETIME(6)  NOT NULL
);

CREATE INDEX idx_pricing_banned_country_country_business_account_id ON pricing_banned_country (calling_code, business_account_id);
