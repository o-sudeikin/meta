-- liquibase formatted sql
-- changeset create-pricing-table:1
CREATE TABLE pricing
(
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    country             VARCHAR(255)   NOT NULL,
    business_account_id VARCHAR(255)   NOT NULL,
    price               DECIMAL(19, 2) NOT NULL,
    currency            VARCHAR(3)     NOT NULL,
    start_date          TIMESTAMP      NOT NULL,
    end_date            TIMESTAMP      NOT NULL,
    display_timezone    VARCHAR(255)   NOT NULL,
    is_blocked          BOOLEAN        NOT NULL DEFAULT FALSE,
    created_at          DATETIME(6)    NOT NULL,
    updated_at          DATETIME(6)    NOT NULL
);

CREATE INDEX idx_pricing_country_business_account_id ON pricing (country, business_account_id);
