package com.telxira.smsportal.meta.outbound.fileservice;

import com.telxira.smsportal.meta.core.cache.FileMetadataCacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.auth.signer.AwsS3V4Signer;
import software.amazon.awssdk.core.client.config.ClientOverrideConfiguration;
import software.amazon.awssdk.core.client.config.SdkAdvancedClientOption;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3AsyncClient;
import software.amazon.awssdk.services.s3.S3Configuration;

import java.net.URI;

@Configuration
@EnableConfigurationProperties(PremiseAwsConfig.class)
@RequiredArgsConstructor
public class FileServiceConfig {
    public static final String PREMISE_AWS_S3_CLIENT = "fileserviceAWSS3";

    private final PremiseAwsConfig config;

    @Bean
    public FileService fileService(
            @Qualifier(PREMISE_AWS_S3_CLIENT) S3AsyncClient amazonS3,
            @Value("${whatsapp.attachments.s3.storage.url}") String storageUrl,
            @Value("${attachments.s3.bucket}") String bucketName
    ) {
        return new S3FileService(amazonS3, storageUrl, bucketName);
    }

    @Bean
    public RemoteFileDownloader fromUrlFileDownloader(WebClient.Builder webClientBuilder, FileMetadataCacheService fileMetadataCacheService) {
        return new FromUrlFileDownloader(webClientBuilder, fileMetadataCacheService);
    }

    @Bean(PREMISE_AWS_S3_CLIENT)
    public S3AsyncClient amazonS3() {
        return S3AsyncClient.builder()
                .endpointOverride(URI.create(config.endpoint())).region(Region.of(config.region()))
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(config.credentials().accessKey(), config.credentials().secretKey())))
                .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build())
                .overrideConfiguration(
                        ClientOverrideConfiguration.builder().putAdvancedOption(
                                SdkAdvancedClientOption.SIGNER, AwsS3V4Signer.create()
                        ).build()
                )
                .build();
    }
}
