package com.telxira.smsportal.meta.outbound.rest.examples;

import lombok.experimental.UtilityClass;

@UtilityClass
public class StatisticMessagesTenantControllerExamples {

    public static final String RESPONSE_BALANCE_OVERVIEW_TIERS = """
            {
                  "dailyStats": {
                      "2025-08-06": {
                          "countries": {
                              "UA": {
                                  "defaultCategories": {},
                                  "tiers": {
                                      "UTILITY": {
                                          "amount": 3,
                                          "unitCost": 6.0000,
                                          "totalCost": 18.0000
                                      }
                                  },
                                  "totalCostTiers": 18.0000,
                                  "defaultCategoriesTotalCostPerCountry": 0
                              }
                          },
                          "service": 0,
                          "authentication": 0,
                          "marketing": 0,
                          "totalCostPerDay": 18.0000,
                          "authenticationInternational": 0,
                          "utility": 3
                      }
                  }
              }
            """;

    public static final String RESPONSE_BALANCE_OVERVIEW_DEFAULT = """
            {
                "dailyStats": {
                    "2025-07-14": {
                        "countries": {
                            "PL": {
                                "defaultCategories": {
                                    "MARKETING": {
                                        "amount": 1,
                                        "unitCost": 0.0010,
                                        "totalCost": 0.0010
                                    }
                                },
                                "tiers": {},
                                "totalCostTiers": 0,
                                "totalCostDefaultCategories": 0.0010
                            }
                        },
                        "service": 0,
                        "marketing": 1,
                        "totalCostPerDay": 0.0010,
                        "authentication": 0,
                        "authenticationInternational": 0,
                        "utility": 0
                    },
                    "2025-07-10": {
                        "countries": {
                            "PK": {
                                "defaultCategories": {
                                    "MARKETING": {
                                        "amount": 1,
                                        "unitCost": 0.1000,
                                        "totalCost": 0.1000
                                    }
                                },
                                "tiers": {},
                                "totalCostTiers": 0,
                                "totalCostDefaultCategories": 0.1000
                            }
                        },
                        "service": 0,
                        "marketing": 1,
                        "totalCostPerDay": 0.1000,
                        "authentication": 0,
                        "authenticationInternational": 0,
                        "utility": 0
                    }
                }
            }
            """;
    public static final String RESPONSE_STATISTIC_MONTH = """
            {
                "messagesStatistics": {
                    "6": {
                        "paidMessageCount": 3,
                        "freeMessageCount": 0,
                        "messageCount": 3
                    },
                    "7": {
                        "paidMessageCount": 7,
                        "freeMessageCount": 2,
                        "messageCount": 9
                    },
                    "8": {
                        "paidMessageCount": 0,
                        "freeMessageCount": 1,
                        "messageCount": 1
                    },
                    "12": {
                        "paidMessageCount": 1,
                        "freeMessageCount": 0,
                        "messageCount": 1
                    }
                }
            }
            """;

    public static final String RESPONSE_STATISTIC_YEAR = """
            {
                "messagingStatistics": {
                    "AUGUST": {
                        "paidMessageCount": 10,
                        "freeMessageCount": 3,
                        "messageCount": 13
                    },
                    "JULY": {
                        "paidMessageCount": 129,
                        "freeMessageCount": 21,
                        "messageCount": 150
                    }
                }
            }
            """;
}
