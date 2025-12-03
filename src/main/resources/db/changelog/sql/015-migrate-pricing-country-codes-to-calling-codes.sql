-- liquibase formatted sql
-- changeset migrate-pricing-country-codes-to-calling-codes:1

ALTER TABLE pricing
    ADD COLUMN calling_code INT NOT NULL;

UPDATE pricing p
    JOIN dictionary_dial_code ddc ON p.country = ddc.code
SET p.calling_code = ddc.dial_code;

ALTER TABLE pricing
    DROP COLUMN country;
