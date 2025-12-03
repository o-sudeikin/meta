package com.telxira.smsportal.meta.expose.tenancy;

import com.telxira.smsportal.meta.core.model.FeatureFlag;

import java.util.Map;

public record MetaTenantConfigDto(Map<FeatureFlag, Boolean> featureFlags) { }
