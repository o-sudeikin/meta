-- liquibase formatted sql

-- changeset o.sudeikin:028-1 stripComments:true
-- comment: recreate table auth_international_countries table
DROP TABLE auth_international_countries;

CREATE TABLE auth_international_countries(
  calling_code     INT    NOT NULL,
  country_name     varchar(255),
  rate_eligibility bit(1) NOT NULL
);

ALTER TABLE auth_international_countries
    ADD CONSTRAINT auth_international_countries_pk
        PRIMARY KEY (calling_code, country_name);

INSERT INTO auth_international_countries (calling_code, country_name, rate_eligibility)
VALUES ('20', 'Egypt', false),
       ('234', 'Nigeria', false),
       ('27', 'South Africa', false),
       ('60', 'Malaysia', false),
       ('62', 'Indonesia', false),
       ('91', 'India', false),
       ('92', 'Pakistan', false),
       ('966', 'Saudi Arabia', false),
       ('971', 'United Arab Emirates', false);