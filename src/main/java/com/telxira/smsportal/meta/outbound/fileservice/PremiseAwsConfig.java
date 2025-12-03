package com.telxira.smsportal.meta.outbound.fileservice;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("premise.aws")
public record PremiseAwsConfig(PremiseCredentials credentials, String region, String endpoint) {
    record PremiseCredentials(String accessKey, String secretKey) {
        //empty by design
    }
}
