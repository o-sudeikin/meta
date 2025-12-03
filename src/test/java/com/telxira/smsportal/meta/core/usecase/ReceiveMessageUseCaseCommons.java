package com.telxira.smsportal.meta.core.usecase;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.TestAsyncConfig;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.outbound.persistence.*;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
import org.springframework.context.annotation.Import;
import org.springframework.data.auditing.AuditingHandler;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.junit.jupiter.Testcontainers;
import software.amazon.awssdk.core.async.AsyncRequestBody;
import software.amazon.awssdk.services.s3.S3AsyncClient;
import software.amazon.awssdk.services.s3.model.ObjectCannedACL;

import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@Slf4j
@DirtiesContext
@Testcontainers
@AutoConfigureWireMock(port = 0)
@TestPropertySource(properties = {
        "whatsapp.api.url=http://localhost:${wiremock.server.port}",
        "server.public.media.base.endpoint=https://example.com/media"
})
@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureTestDatabase(replace = NONE)
@Import(TestAsyncConfig.class)
abstract class ReceiveMessageUseCaseCommons {

    protected static final String BUCKET_POLICY = """
            {
                "Version": "2012-10-17",
                "Statement": [
                    {
                        "Effect": "Allow",
                        "Principal": "*",
                        "Action": "s3:GetObject",
                        "Resource": "arn:aws:s3:::%s/*"
                    }
                ]
            }
            """;

    @Autowired
    protected WebTestClient webClient;

    @Autowired
    private MetaTenantEntityRepository tenantRepository;

    @Autowired
    private MetaAccountEntityRepository accountRepository;

    @Autowired
    private MetaTargetEntityRepository targetRepository;

    @Autowired
    protected MetaMessageEntityRepository messageRepository;


    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private S3AsyncClient amazonS3;

    @Value("${attachments.s3.bucket}")
    private String bucketName;

    @MockBean
    protected DateTimeProvider dateTimeProvider;

    @SpyBean
    protected AuditingHandler auditingHandler;


    @AfterEach
    void tearDown() {
        messageRepository.deleteAll();
        targetRepository.deleteAll();
        accountRepository.deleteAll();
        tenantRepository.deleteAll();
    }

    @SneakyThrows
    protected void uploadFile(String filename) {
        amazonS3.putObject(
                builder -> builder
                        .bucket(bucketName)
                        .key(filename)
                        .acl(ObjectCannedACL.PUBLIC_READ),
                AsyncRequestBody.fromBytes("this is the file content".getBytes())
        ).get();
    }

    @SneakyThrows
    protected String toString(JsonNode jsonNode) {
        return objectMapper.writeValueAsString(jsonNode);
    }

    protected static MetaMessage withoutIdsAndAccount(MetaMessage message) {
        return message
                .id(null)
                .metaMessageRate(null)
                .target(message.target()
                        .id(null)
                        .phoneNumber(null));
    }

    protected static MetaMessage withoutIdsAndAccountButWithTargetId(MetaMessage message) {
        return message
                .id(null)
                .metaMessageRate(null)
                .target(message.target()
                        .phoneNumber(null));
    }

}
