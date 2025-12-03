package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.core.model.SmsCampaignStatus;

import java.util.List;

public interface SmsCampaignLogGrpcRepository {
    List<SmsCampaignStatus> retrieveSmsCampaignStatuses(Long campaignId, List<String> receivers);
}
