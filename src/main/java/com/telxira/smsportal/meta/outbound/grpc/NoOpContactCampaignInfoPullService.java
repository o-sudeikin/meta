package com.telxira.smsportal.meta.outbound.grpc;

import com.telxira.smsportal.meta.core.model.ContactCampaignInfo;
import com.telxira.smsportal.meta.core.require.ContactCampaignInfoPullService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Component
@Profile("!local & !dev & !test & !uat & !gms-cloud")
public class NoOpContactCampaignInfoPullService implements ContactCampaignInfoPullService {

    @Override
    public List<ContactCampaignInfo> retrieveContactCampaignInfo(UUID customerUuid, Set<String> destinations) {
        log.info("GRPC Disabled, returning empty list");
        return List.of();
    }
}
