package com.telxira.smsportal.meta.core.model;

import java.time.Instant;

public record SmsCampaignStatus(String sender, String phoneNumber,
                                String message, Integer numParts,
                                String status, Instant createdAt) {
}
