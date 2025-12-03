-- liquibase formatted sql
-- changeset support-pricing-dates-beyond-2038:1

ALTER TABLE pricing
    MODIFY start_date DATETIME(6),
    MODIFY end_date DATETIME(6);
