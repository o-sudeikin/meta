-- liquibase formatted sql

-- changeset o.sudeikin:029-1 stripComments:true
-- comment: add invoice table
CREATE TABLE IF NOT EXISTS invoices(
    id                       VARCHAR(255)       NOT NULL,
    amount                   DECIMAL(19, 2)     NULL,
    currency                 VARCHAR(255)       NOT NULL,
    status                   VARCHAR(255)       NULL,
    business_account_id      VARCHAR(255)       NOT NULL,
    customer_name            VARCHAR(255)       NOT NULL,
    issue_date               datetime           NULL,
    sale_date                datetime           NULL,
    due_date                 datetime           NULL,
    period_from              datetime           NULL,
    period_to                datetime           NULL,
    deleted                  BIT(1) DEFAULT 0   NULL,
    errors                   VARCHAR(255)       NULL,
    pdf_url                  VARCHAR(255)       NULL,
    xls_url                  VARCHAR(255)       NULL,
    CONSTRAINT PK_INVOICE PRIMARY KEY (id)
);
create index invoices_business_account_id_index
    on invoices (business_account_id);