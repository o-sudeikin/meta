package com.telxira.smsportal.pricing.adapter.inbound.rest;

public final class PricingTierRangeControllerExamples {
    public static final String PRICING_TIER_RANGE_AVAILABLE_RESPONSE = """
            {
                 "countries": {
                     "48": [
                         {
                             "status": "ACTIVE",
                             "schedule": {
                                 "validFrom": "2025-09-10",
                                 "validTo": "2025-09-30"
                             }
                         }
                     ],
                     "20": [
                         {
                             "status": "FUTURE",
                             "schedule": {
                                 "validFrom": "2025-10-10"
                             }
                         }
                     ]
                 }
             }
            """;
}
