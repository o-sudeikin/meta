-- liquibase formatted sql
-- changeset pricing-change-decimal-format:1

ALTER TABLE pricing
    MODIFY marketing_price DECIMAL(19, 4),
    MODIFY utility_price DECIMAL(19, 4),
    MODIFY authentication_price DECIMAL(19, 4),
    MODIFY service_price DECIMAL(19, 4);