-- liquibase formatted sql
-- changeset pricing-multiple-prices:1

ALTER TABLE pricing
    ADD COLUMN marketing_price      DECIMAL(19, 2) NOT NULL,
    ADD COLUMN utility_price        DECIMAL(19, 2) NOT NULL,
    ADD COLUMN authentication_price DECIMAL(19, 2) NOT NULL,
    ADD COLUMN service_price        DECIMAL(19, 2) NOT NULL,
    ADD COLUMN update_reason        TEXT;

UPDATE pricing
SET marketing_price      = price,
    utility_price        = price,
    authentication_price = price;

ALTER TABLE pricing
    DROP COLUMN price,
    DROP COLUMN currency,
    DROP COLUMN display_timezone;
