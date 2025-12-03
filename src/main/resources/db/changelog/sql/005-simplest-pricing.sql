-- liquibase formatted sql

-- changeset add-dictionary-country-codes:1
CREATE TABLE IF NOT EXISTS dictionary_dial_code (
                                            `dial_code` VARCHAR(10) NOT NULL,
                                            `name` VARCHAR(100) NOT NULL,
                                            `code` CHAR(2) NOT NULL,
                                            PRIMARY KEY (`dial_code`)
);

-- changeset insert-dictionary-data:2
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Afghanistan', '93', 'AF');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Åland Islands/Finland', '358', 'AX');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Albania', '355', 'AL');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Algeria', '213', 'DZ');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('American Samoa', '1684', 'AS');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Andorra', '376', 'AD');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Angola', '244', 'AO');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Anguilla', '1264', 'AI');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Antarctica/Norfolk Island', '672', 'AQ');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Antigua and Barbuda', '1268', 'AG');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Argentina', '54', 'AR');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Armenia', '374', 'AM');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Aruba', '297', 'AW');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Australia/Christmas Island/Cocos (Keeling) Islands', '61', 'AU');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Austria', '43', 'AT');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Azerbaijan', '994', 'AZ');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Bahamas', '1242', 'BS');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Bahrain', '973', 'BH');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Bangladesh', '880', 'BD');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Barbados', '1246', 'BB');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Belarus', '375', 'BY');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Belgium', '32', 'BE');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Belize', '501', 'BZ');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Benin', '229', 'BJ');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Bermuda', '1441', 'BM');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Bhutan', '975', 'BT');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Bolivia, Plurinational State of bolivia', '591', 'BO');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Bosnia and Herzegovina', '387', 'BA');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Botswana', '267', 'BW');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Norway/Svalbard and Jan Mayen/Bouvet Island', '47', 'BV');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Brazil', '55', 'BR');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('British Indian Ocean Territory', '246', 'IO');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Brunei Darussalam', '673', 'BN');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Bulgaria', '359', 'BG');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Burkina Faso', '226', 'BF');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Burundi', '257', 'BI');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Cambodia', '855', 'KH');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Cameroon', '237', 'CM');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Cape Verde', '238', 'CV');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Cayman Islands', '345', 'KY');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Central African Republic', '236', 'CF');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Chad', '235', 'TD');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Chile', '56', 'CL');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('China', '86', 'CN');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Colombia', '57', 'CO');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Comoros', '269', 'KM');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Congo', '242', 'CG');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Congo, The Democratic Republic of the Congo', '243', 'CD');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Cook Islands', '682', 'CK');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Costa Rica', '506', 'CR');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Cote d''Ivoire', '225', 'CI');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Croatia', '385', 'HR');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Cuba', '53', 'CU');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Cyprus', '357', 'CY');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Czech Republic', '420', 'CZ');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Denmark', '45', 'DK');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Djibouti', '253', 'DJ');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Dominica', '1767', 'DM');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Dominican Republic', '1849', 'DO');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Ecuador', '593', 'EC');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Egypt', '20', 'EG');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('El Salvador', '503', 'SV');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Equatorial Guinea', '240', 'GQ');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Eritrea', '291', 'ER');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Estonia', '372', 'EE');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Ethiopia', '251', 'ET');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Faroe Islands', '298', 'FO');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Fiji', '679', 'FJ');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('France', '33', 'FR');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('French Guiana', '594', 'GF');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('French Polynesia', '689', 'PF');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('French Southern Territories/Reunion/Mayotte', '262', 'TF');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Gabon', '241', 'GA');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Gambia', '220', 'GM');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Georgia', '995', 'GE');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Germany', '49', 'DE');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Ghana', '233', 'GH');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Gibraltar', '350', 'GI');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Greece', '30', 'GR');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Greenland', '299', 'GL');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Grenada', '1473', 'GD');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Guam', '1671', 'GU');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Guatemala', '502', 'GT');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('United Kingdom/Guernsey/Isle of Man/Jersey', '44', 'GG');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Guinea', '224', 'GN');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Guinea-Bissau', '245', 'GW');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Guyana', '592', 'GY');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Haiti', '509', 'HT');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Heard Island and Mcdonald Islands', '0', 'HM');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Holy See (Vatican City State)', '379', 'VA');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Honduras', '504', 'HN');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Hong Kong', '852', 'HK');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Hungary', '36', 'HU');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Iceland', '354', 'IS');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('India', '91', 'IN');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Indonesia', '62', 'ID');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Iran, Islamic Republic of Persian Gulf', '98', 'IR');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Iraq', '964', 'IQ');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Ireland', '353', 'IE');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Israel', '972', 'IL');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Italy', '39', 'IT');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Jamaica', '1876', 'JM');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Japan', '81', 'JP');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Jordan', '962', 'JO');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Kenya', '254', 'KE');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Kiribati', '686', 'KI');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Korea, Democratic People''s Republic of Korea', '850', 'KP');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Korea, Republic of South Korea', '82', 'KR');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Kuwait', '965', 'KW');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Kyrgyzstan', '996', 'KG');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Laos', '856', 'LA');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Latvia', '371', 'LV');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Lebanon', '961', 'LB');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Lesotho', '266', 'LS');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Liberia', '231', 'LR');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Libyan Arab Jamahiriya', '218', 'LY');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Liechtenstein', '423', 'LI');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Lithuania', '370', 'LT');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Luxembourg', '352', 'LU');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Macao', '853', 'MO');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Macedonia', '389', 'MK');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Madagascar', '261', 'MG');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Malawi', '265', 'MW');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Malaysia', '60', 'MY');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Maldives', '960', 'MV');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Mali', '223', 'ML');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Malta', '356', 'MT');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Marshall Islands', '692', 'MH');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Martinique', '596', 'MQ');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Mauritania', '222', 'MR');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Mauritius', '230', 'MU');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Mexico', '52', 'MX');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Micronesia, Federated States of Micronesia', '691', 'FM');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Moldova', '373', 'MD');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Monaco', '377', 'MC');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Mongolia', '976', 'MN');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Montenegro', '382', 'ME');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Montserrat', '1664', 'MS');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Morocco', '212', 'MA');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Mozambique', '258', 'MZ');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Myanmar', '95', 'MM');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Namibia', '264', 'NA');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Nauru', '674', 'NR');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Nepal', '977', 'NP');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Netherlands', '31', 'NL');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Netherlands Antilles', '599', 'AN');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('New Caledonia', '687', 'NC');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('New Zealand', '64', 'NZ');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Nicaragua', '505', 'NI');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Niger', '227', 'NE');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Nigeria', '234', 'NG');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Niue', '683', 'NU');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Northern Mariana Islands', '1670', 'MP');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Oman', '968', 'OM');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Pakistan', '92', 'PK');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Palau', '680', 'PW');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Palestinian Territory, Occupied', '970', 'PS');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Panama', '507', 'PA');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Papua New Guinea', '675', 'PG');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Paraguay', '595', 'PY');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Peru', '51', 'PE');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Philippines', '63', 'PH');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Pitcairn', '872', 'PN');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Poland', '48', 'PL');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Portugal', '351', 'PT');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Puerto Rico', '1939', 'PR');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Qatar', '974', 'QA');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Romania', '40', 'RO');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Russia/Kazakhstan', '7', 'RU');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Rwanda', '250', 'RW');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Guadeloupe/Saint Barthelemy/Saint Martin', '590', 'BL');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Saint Helena, Ascension and Tristan Da Cunha', '290', 'SH');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Saint Kitts and Nevis', '1869', 'KN');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Saint Lucia', '1758', 'LC');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Saint Pierre and Miquelon', '508', 'PM');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Saint Vincent and the Grenadines', '1784', 'VC');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Samoa', '685', 'WS');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('San Marino', '378', 'SM');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Sao Tome and Principe', '239', 'ST');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Saudi Arabia', '966', 'SA');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Senegal', '221', 'SN');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Serbia', '381', 'RS');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Seychelles', '248', 'SC');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Sierra Leone', '232', 'SL');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Singapore', '65', 'SG');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Slovakia', '421', 'SK');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Slovenia', '386', 'SI');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Solomon Islands', '677', 'SB');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Somalia', '252', 'SO');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('South Africa', '27', 'ZA');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('South Sudan', '211', 'SS');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('South Georgia and the South Sandwich Islands/Falkland Islands (Malvinas)', '500', 'GS');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Spain', '34', 'ES');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Sri Lanka', '94', 'LK');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Sudan', '249', 'SD');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Suriname', '597', 'SR');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Swaziland', '268', 'SZ');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Sweden', '46', 'SE');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Switzerland', '41', 'CH');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Syrian Arab Republic', '963', 'SY');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Taiwan', '886', 'TW');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Tajikistan', '992', 'TJ');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Tanzania, United Republic of Tanzania', '255', 'TZ');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Thailand', '66', 'TH');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Timor-Leste', '670', 'TL');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Togo', '228', 'TG');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Tokelau', '690', 'TK');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Tonga', '676', 'TO');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Trinidad and Tobago', '1868', 'TT');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Tunisia', '216', 'TN');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Turkey', '90', 'TR');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Turkmenistan', '993', 'TM');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Turks and Caicos Islands', '1649', 'TC');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Tuvalu', '688', 'TV');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Uganda', '256', 'UG');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Ukraine', '380', 'UA');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('United Arab Emirates', '971', 'AE');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Canada/United States', '1', 'US');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Uruguay', '598', 'UY');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Uzbekistan', '998', 'UZ');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Vanuatu', '678', 'VU');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Venezuela, Bolivarian Republic of Venezuela', '58', 'VE');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Vietnam', '84', 'VN');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Virgin Islands, British', '1284', 'VG');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Virgin Islands, U.S.', '1340', 'VI');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Wallis and Futuna', '681', 'WF');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Yemen', '967', 'YE');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Zambia', '260', 'ZM');
INSERT INTO dictionary_dial_code (name, dial_code, code) VALUES ('Zimbabwe', '263', 'ZW');


-- changeset price-list-table:3
CREATE TABLE IF NOT EXISTS `meta_price_list` (
                                                  id BIGINT NOT NULL AUTO_INCREMENT,
                                                  tenant_id BIGINT NOT NULL,
                                                  country_code INT NOT NULL,
                                                  marketing_price DECIMAL(10,4) NOT NULL,
                                                  utility_price DECIMAL(10,4) NOT NULL,
                                                  authentication_price DECIMAL(10,4) NOT NULL,
                                                  service_price DECIMAL(10,4) NOT NULL,
                                                  PRIMARY KEY (`id`),
                                                  FOREIGN KEY (`tenant_id`)
                                                      REFERENCES `meta_tenant` (`id`) ON DELETE CASCADE
);

