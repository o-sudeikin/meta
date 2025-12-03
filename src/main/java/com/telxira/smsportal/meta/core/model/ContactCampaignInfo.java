package com.telxira.smsportal.meta.core.model;

public record ContactCampaignInfo(
        String name,
        String number,
        Boolean foundInContacts,
        Long contactId,
        Long campaignId,
        String campaignName
) {
}
