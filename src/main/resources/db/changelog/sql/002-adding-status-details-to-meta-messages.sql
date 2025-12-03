-- liquibase formatted sql

-- changeset add_message_status_details:1
alter table meta_message
    add column `status_details`  varchar(255)        null;
