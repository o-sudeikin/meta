-- liquibase formatted sql

--changeset mieszko:10
CREATE TABLE IF NOT EXISTS `meta_message_last_fetch_time`
(
    account_id varchar(255) NOT NULL,
    target_id varchar(255) NOT NULL,
    last_fetch_time DATETIME(6) NOT NULL,
    CONSTRAINT viber_message_last_fetch_time_pk PRIMARY KEY (account_id,target_id)
)
--rollback DROP TABLE meta_message_last_fetch_time

--changeset mieszko:11
CREATE INDEX meta_message_created_at_IDX USING BTREE ON meta_message (created_at);
--rollback DROP INDEX meta_message_created_at_IDX ON meta_message