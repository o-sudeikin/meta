package com.telxira.smsportal.meta.outbound.grpc;

import com.telxira.SmsCampaignStatusesPullServiceGrpc;
import com.telxira.SmsCampaignStatusesRequest;
import com.telxira.SmsCampaignStatusesResponse;
import com.telxira.SmsMessage;
import com.telxira.smsportal.meta.core.model.SmsCampaignStatus;
import com.telxira.smsportal.meta.core.require.SmsCampaignLogGrpcRepository;
import com.telxira.smsportal.meta.outbound.exception.GrpcResponseException;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import lombok.extern.log4j.Log4j2;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.ArrayList;
import java.util.List;

@Component
@Log4j2
@Profile({"local", "dev", "test", "uat", "gms-cloud"})
public class SmsCampaignStatusesGrpcRepository implements SmsCampaignLogGrpcRepository {
    @GrpcClient("smsBackendClient")
    private SmsCampaignStatusesPullServiceGrpc.SmsCampaignStatusesPullServiceBlockingStub blockingStub;

    public List<SmsCampaignStatus> retrieveSmsCampaignStatuses(Long campaignId, List<String> receivers) {
        log.info("Retrieving campaign statuses for campaign id: {}", campaignId);
        SmsCampaignStatusesRequest request = SmsCampaignStatusesRequest.newBuilder()
                .setCampaignId(campaignId)
                .addAllReceivers(receivers)
                .build();
        try {
            List<SmsCampaignStatus> smsCampaignStatuses = new ArrayList<>();
            SmsCampaignStatusesResponse smsCampaignStatusesResponse = blockingStub.retrieveSmsCampaignStatuses(request);

            smsCampaignStatusesResponse.getContentList()
                    .forEach(smsMessage -> smsCampaignStatuses.add(buildSmsCampaignStatus(smsMessage)));
            log.info("Retrieved {} campaign statuses for campaign id: {}", smsCampaignStatuses.size(), campaignId);
            return smsCampaignStatuses;
        } catch (StatusRuntimeException e) {
            Status.Code statusCode = e.getStatus().getCode();

            switch (statusCode) {
                case INVALID_ARGUMENT:
                    log.info("Invalid campaign id: {}", campaignId);
                    throw new GrpcResponseException("Invalid campaign id: " + campaignId, HttpStatus.BAD_REQUEST);

                case NOT_FOUND:
                    log.info("Campaign not found: {}", e.getMessage());
                    throw new GrpcResponseException(e.getMessage(), HttpStatus.NOT_FOUND);

                case INTERNAL:
                    log.info("Internal server error: {}", e.getMessage());
                    throw new GrpcResponseException("Server error occurred while retrieving campaign ", HttpStatus.INTERNAL_SERVER_ERROR);

                default:
                    log.info("Unexpected gRPC error: {} - {}", statusCode, e.getMessage());
                    throw new GrpcResponseException("Unexpected error occurred: " + e.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
            }
        }
    }

    private SmsCampaignStatus buildSmsCampaignStatus(SmsMessage smsMessage) {
        DateTimeFormatter formatter = new DateTimeFormatterBuilder()
                .appendPattern("yyyy-MM-dd'T'HH:mm")
                .optionalStart()
                .appendPattern(":ss")
                .optionalEnd()
                .optionalStart()
                .appendPattern(".SSS")
                .optionalEnd()
                .toFormatter()
                .withZone(ZoneOffset.UTC);

        Instant createDateTime = LocalDateTime.parse(smsMessage.getCreateDateTime(), formatter)
                .toInstant(ZoneOffset.UTC);

        return new SmsCampaignStatus(smsMessage.getSender(), smsMessage.getReceiver(),
                smsMessage.getMessage(), smsMessage.getNumParts(), smsMessage.getLastStatus(), createDateTime);
    }

}
