package com.telxira.smsportal.meta.outbound.grpc;

import com.telxira.smsportal.meta.core.model.SmsCampaignStatus;
import com.telxira.smsportal.meta.core.require.SmsCampaignLogGrpcRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Profile("!local & !dev & !test & !uat & !gms-cloud")
public class NoOpSmsCampaignLogRepository implements SmsCampaignLogGrpcRepository {
    @Override
    public List<SmsCampaignStatus> retrieveSmsCampaignStatuses(Long campaignId, List<String> receivers) {
        return List.of();
    }
}
