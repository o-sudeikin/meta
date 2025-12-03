-- liquibase formatted sql
-- changeset auth-international-table:1
CREATE TABLE auth_international_countries
(
    calling_code     INT    NOT NULL,
    country_name     varchar(255),
    rate_eligibility bit(1) NOT NULL
);

CREATE INDEX idx_auth_international_countries_calling_code ON auth_international_countries (calling_code);

INSERT INTO dictionary_dial_code (dial_code, name, code)
VALUES ('20', 'Egypt', 'EG'),
       ('91', 'India', 'IN'),
       ('60', 'Malaysia', 'MY'),
       ('234', 'Nigeria', 'NG'),
       ('966', 'Saudi Arabia', 'SA'),
       ('27', 'South Africa', 'ZA');

INSERT INTO auth_international_countries (calling_code, country_name, rate_eligibility)
VALUES ('20', 'Egypt', false),
       ('91', 'India', false),
       ('60', 'Malaysia', false),
       ('234', 'Nigeria', false),
       ('966', 'Saudi Arabia', false),
       ('27', 'South Africa', false);

ALTER TABLE pricing
    ADD auth_inter_price DECIMAL(19, 4);
