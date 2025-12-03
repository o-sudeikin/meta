-- liquibase formatted sql

-- changeset create_tenants_table:1
create table meta_tenant
(
    id          bigint auto_increment primary key not null,
    external_id varchar(255)                      not null,
    created_at  datetime(6)                       null,
    updated_at  datetime(6)                       null,
    constraint UK_external_id
        unique (external_id)
);
--rollback drop table meta_tenant;

-- changeset create_accounts_table:2
create table meta_account
(
    id                   bigint auto_increment primary key not null,
    access_token         varchar(255)                      null,
    created_at           datetime(6)                       null,
    external_id          varchar(255)                      null,
    from_phone_number_id varchar(255)                      null,
    updated_at           datetime(6)                       null,
    business_account_id  varchar(255)                      null,
    is_disabled          bit          default b'0'         null,
    meta_app_id          varchar(255)                      null,
    filtering_mode       varchar(255) default 'DEFAULT'    not null,
    channel              varchar(255)                      not null,
    tenant_id            bigint                            null,
    name                 varchar(255)                      null,
    webhook_verify_token varchar(255)                      not null,
    app_id               varchar(255)                      not null,
    constraint UK_external_id
        unique (external_id),
    constraint FK_account_tenant_id
        foreign key (tenant_id) references meta_tenant (id)
);
--rollback drop table meta_account;

create index tenant_id
    on meta_account (tenant_id);

-- changeset create_destination_filter_table:3
create table meta_destination_filter
(
    id             varchar(255) not null primary key,
    account_id     bigint       not null,
    destination    varchar(255) not null,
    filtering_mode varchar(255) not null,
    constraint FK_destination_filter_account_id
        foreign key (account_id) references meta_account (id)
);
--rollback drop table meta_destination_filter;

-- changeset create_target_table:4
create table meta_target
(
    id                         bigint auto_increment primary key not null,
    account_id                 bigint                            not null,
    target_phone_number        varchar(255)                      null,
    created_at                 datetime(6)                       null,
    updated_at                 datetime(6)                       null,
    external_id                varchar(255)                      null,
    country_code               int                               null,
    last_activity              datetime(6)                       null,
    last_message_received_date datetime(6)                       null,
    constraint UK_external_id
        unique (external_id),
    constraint UK_account_id_target_phone_number
        unique (account_id, target_phone_number),
    constraint FK_target_account_id
        foreign key (account_id) references meta_account (id)
);
--rollback drop table meta_target;

-- changeset create_template_table:5
create table meta_template
(
    id                       bigint auto_increment primary key not null,
    account_id               bigint                            not null,
    name                     varchar(255)                      not null,
    meta_message_template_id varchar(255)                      null,
    category                 varchar(255)                      null,
    language_type            varchar(255)                      null,
    status                   varchar(255)                      null,
    external_id              varchar(255)                      null,
    constraint FK_template_account_id
        foreign key (account_id) references meta_account (id)
);
--rollback drop table meta_template;

-- changeset create_message_table:6
create table meta_message
(
    message_type            varchar(31)                       not null,
    id                      bigint auto_increment primary key not null,
    created_at              datetime(6)                       null,
    updated_at              datetime(6)                       null,
    meta_message_id         varchar(255)                      null,
    text                    mediumtext                        null,
    address                 varchar(255)                      null,
    name                    varchar(255)                      null,
    latitude                varchar(255)                      null,
    longitude               varchar(255)                      null,
    filename                varchar(255)                      null,
    caption                 mediumtext                        null,
    link                    varchar(2048)                     null,
    media_id                varchar(255)                      null,
    mime_type               varchar(255)                      null,
    file_size               bigint                            null,
    origin_url              varchar(2048)                     null,
    direction               varchar(8)                        null,
    external_id             varchar(255)                      null,
    target_id               bigint                            not null,
    recent_status           varchar(255)                      null,
    json_content            json                              null,
    meta_message_context_id varchar(255)                      null,
    template_id             bigint                            null,
    tracking_data           varchar(255)                      null,
    message_timestamp       datetime(6)                       null,
    payload                 varchar(255)                      null,
    attachments             json                              null,
    constraint UK_external_id
        unique (external_id),
    constraint UK_meta_message_id
        unique (meta_message_id),
    constraint FK_message_template_id
        foreign key (template_id) references meta_template (id),
    constraint FK_message_target_id
        foreign key (target_id) references meta_target (id)
);
--rollback drop table meta_message;

-- changeset create_message_status_table:7
create table meta_message_status
(
    id                                bigint auto_increment primary key not null,
    created_at                        datetime(6)                       null,
    message_id                        bigint                            not null,
    message_status                    varchar(255)                      null,
    updated_at                        datetime(6)                       null,
    status_timestamp                  datetime(6)                       null,
    conversation_id                   varchar(255)                      null,
    conversation_expiration_timestamp datetime(6)                       null,
    conversation_category             varchar(255)                      null,
    details                           varchar(255)                      null,
    constraint FK_message_status_message_id
        foreign key (message_id) references meta_message (id)
            on delete cascade
);
--rollback drop table meta_message_status;
