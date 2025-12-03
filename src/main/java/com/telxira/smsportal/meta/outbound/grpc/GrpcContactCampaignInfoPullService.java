package com.telxira.smsportal.meta.outbound.grpc;

import com.telxira.ContactCampaignInfoEntry;
import com.telxira.ContactCampaignInfoPullServiceGrpc;
import com.telxira.ContactCampaignInfoRequest;
import com.telxira.ContactCampaignInfoResponse;
import com.telxira.smsportal.meta.core.model.ContactCampaignInfo;
import com.telxira.smsportal.meta.core.require.ContactCampaignInfoPullService;
import com.telxira.smsportal.meta.outbound.exception.GrpcResponseException;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Component
@Profile({"local", "dev", "test", "uat", "gms-cloud"})
public class GrpcContactCampaignInfoPullService implements ContactCampaignInfoPullService {
    @GrpcClient("smsBackendClient")
    private ContactCampaignInfoPullServiceGrpc.ContactCampaignInfoPullServiceBlockingStub blockingStub;

    @Override
    public List<ContactCampaignInfo> retrieveContactCampaignInfo(UUID customerUuid, Set<String> destinations) {
        ContactCampaignInfoRequest request = ContactCampaignInfoRequest.newBuilder()
                .setCustomerUuid(customerUuid.toString())
                .addAllDestinations(destinations)
                .build();

        try {
            ContactCampaignInfoResponse grpcResponse = blockingStub.retrieveContactCampaignInfo(request);

            return grpcResponse.getContentList().stream()
                    .map(this::buildFromResponse)
                    .toList();
        } catch (StatusRuntimeException e) {
            Status.Code statusCode = e.getStatus().getCode();

            switch (statusCode) {
                case INVALID_ARGUMENT:
                    log.error("[GRPC] Invalid argument", e);
                    throw new GrpcResponseException("Invalid arguments: " + e.getMessage(), HttpStatus.BAD_REQUEST);

                case NOT_FOUND:
                    log.error("[GRPC] not found: {}", e.getMessage(), e);
                    throw new GrpcResponseException(e.getMessage(), HttpStatus.NOT_FOUND);

                case INTERNAL:
                    log.error("Internal server error: {}", e.getMessage(), e);
                    throw new GrpcResponseException("Server error occurred while retrieving campaign ", HttpStatus.INTERNAL_SERVER_ERROR);

                default:
                    log.error("Unexpected gRPC error: {} - {}", statusCode, e.getMessage(), e);
                    throw new GrpcResponseException("Unexpected error occurred: " + e.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
            }
        }
    }

    private ContactCampaignInfo buildFromResponse(ContactCampaignInfoEntry entry) {
        return new ContactCampaignInfo(entry.getName(), entry.getNumber(), entry.getFoundInContacts(), entry.getContactId(),
                entry.getCampaignId(), entry.getCampaignName());
    }
}
