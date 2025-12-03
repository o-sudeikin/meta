package com.telxira.smsportal.meta;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.auditing.AuditingHandler;

@TestConfiguration
public class MockedAuditingEntityListenerConfig {

    @MockBean
    AuditingHandler auditingHandler;
}
