-- liquibase formatted sql
-- changeset create_phone_number_table:1
CREATE TABLE meta_phone_number (
                                   id bigint auto_increment primary key not null,
                                   account_id BIGINT NOT NULL,
                                   from_phone_number_id VARCHAR(255) UNIQUE NOT NULL,
                                   external_id VARCHAR(255) UNIQUE NOT NULL
);

-- changeset create_phone_number_table:2
INSERT INTO meta_phone_number (account_id, from_phone_number_id, external_id)
SELECT id, from_phone_number_id, external_id
FROM meta_account;

-- changeset create_phone_number_table:3
ALTER TABLE meta_target
    ADD COLUMN phone_number_id BIGINT;

UPDATE meta_target AS mt
    JOIN meta_phone_number AS mpn
    ON mt.account_id = mpn.account_id
SET mt.phone_number_id = mpn.id;

-- changeset create_phone_number_table:4
ALTER TABLE meta_target
    DROP CONSTRAINT FK_target_account_id;

ALTER TABLE meta_target
    ADD CONSTRAINT FK_target_phone_number_id
        FOREIGN KEY (phone_number_id)
            REFERENCES meta_phone_number (id);

-- changeset create_phone_number_table:5
ALTER TABLE meta_target
    DROP CONSTRAINT UK_account_id_target_phone_number;

ALTER TABLE meta_target
    ADD CONSTRAINT UK_phone_number_id_target_phone_number
        UNIQUE (phone_number_id, target_phone_number);

-- changeset create_phone_number_table:6
ALTER TABLE meta_target
    DROP COLUMN account_id;

ALTER TABLE meta_account
    ADD CONSTRAINT UK_business_account_id
        UNIQUE (business_account_id);

-- changeset create_phone_number_table:7
alter table meta_destination_filter
    drop constraint FK_destination_filter_account_id;

alter table meta_destination_filter
    rename column account_id to phone_number_id;

-- changeset create_phone_number_table:8
alter table meta_destination_filter
    add constraint FK_destination_filter_phone_number_id
        foreign key (phone_number_id) references meta_account (id);





