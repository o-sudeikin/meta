package com.telxira.smsportal.meta.core.model.message;

import com.telxira.smsportal.meta.expose.StatusType;

public interface CampaignMessageStatistics {

    StatusType getLastEvent();

    Long getCount();
}
