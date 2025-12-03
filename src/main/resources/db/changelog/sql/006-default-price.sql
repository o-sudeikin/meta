-- liquibase formatted sql

-- changeset create price list monthly fee:1
CREATE TABLE IF NOT EXISTS `whatsapp_price_list_monthly_fee`
(
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `tenant_id` BIGINT NOT NULL,
    `fee` DECIMAL(10,4) NOT NULL,
    `default_marketing_price` DECIMAL(10,4) NOT NULL,
    `default_service_price` DECIMAL(10,4) NOT NULL,
    `default_authentication_price` DECIMAL(10,4) NOT NULL,
    `default_utility_price` DECIMAL(10,4) NOT NULL,
    PRIMARY KEY (`id`),
    FOREIGN KEY (`tenant_id`)
        REFERENCES `meta_tenant` (`id`) ON DELETE CASCADE
);

