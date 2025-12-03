package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.core.model.ContactCampaignInfo;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface ContactCampaignInfoPullService {
    List<ContactCampaignInfo> retrieveContactCampaignInfo(UUID customerUuid, Set<String> destinations);
}
