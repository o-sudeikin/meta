-- liquibase formatted sql

-- changeset campaign:1
CREATE TABLE meta_message_campaign
(
    campaign_id  bigint NOT NULL,
    message_id  bigint NOT NULL,
    PRIMARY KEY (campaign_id, message_id),
    CONSTRAINT FK_message_campaign_message_id FOREIGN KEY (message_id) REFERENCES meta_message (id)
);
--rollback DROP TABLE meta_message_campaign;

-- changeset campaign:2
ALTER TABLE meta_message ADD COLUMN campaign_id BIGINT null;