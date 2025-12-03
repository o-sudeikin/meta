-- liquibase formatted sql

-- changeset template_uniq_name_and_external_id:1
ALTER TABLE meta_template
    ADD CONSTRAINT unique_name_meta_message_template_id UNIQUE (name, meta_message_template_id);
--rollback ALTER TABLE meta_template DROP INDEX unique_name_meta_message_template_id;
