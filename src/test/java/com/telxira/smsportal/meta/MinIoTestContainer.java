package com.telxira.smsportal.meta;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.testcontainers.containers.MinIOContainer;

public final class MinIoTestContainer {

    private static final String MINIO_IMAGE = "minio/minio:RELEASE.2023-09-04T19-57-37Z";

    public static MinIOContainer createMinIo() {
        return new MinIOContainer(MINIO_IMAGE);
    }

    public static void registerProperties(DynamicPropertyRegistry registry, MinIOContainer minIo) {
        registry.add("premise.aws.credentials.accessKey", minIo::getUserName);
        registry.add("premise.aws.credentials.secretKey", minIo::getPassword);
        registry.add("premise.aws.endpoint", minIo::getS3URL);
        registry.add("whatsapp.attachments.s3.storage.url", minIo::getS3URL);
    }
}
