package com.telxira.smsportal.meta.outbound.grpc;

import com.telxira.ResellerCustomerRequest;
import com.telxira.ResellerCustomerResponse;
import com.telxira.ResellerPullServiceGrpc;
import com.telxira.smsportal.meta.core.require.ResellerRepository;
import com.telxira.smsportal.meta.core.vo.ResellerCustomerInfo;
import com.telxira.smsportal.meta.outbound.exception.GrpcResponseException;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import lombok.extern.log4j.Log4j2;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
@Log4j2
@Profile({"local", "dev", "test", "uat", "gms-cloud"})
public class ResellerGrpcRepository implements ResellerRepository {
    @GrpcClient("smsBackendClient")
    private ResellerPullServiceGrpc.ResellerPullServiceBlockingStub blockingStub;

    @Override
    public ResellerCustomerInfo retrieveCustomerIdsForReseller(UUID resellerId) {
        ResellerCustomerRequest request = ResellerCustomerRequest.newBuilder()
                .setCustomerResellerUuid(resellerId.toString())
                .build();
        try {
            ResellerCustomerResponse resellerCustomerResponse = blockingStub.retrieveCustomerIdsForReseller(request);
            List<UUID> customerIds = new ArrayList<>();
            for (int i = 0; i < resellerCustomerResponse.getCustomerIdsCount(); i++) {
                UUID customerUuid = UUID.fromString(resellerCustomerResponse.getCustomerIds(i));
                customerIds.add(customerUuid);
            }
            return new ResellerCustomerInfo(resellerCustomerResponse.getIsReseller(), customerIds);
        } catch (StatusRuntimeException e) {
            Status.Code statusCode = e.getStatus().getCode();

            switch (statusCode) {
                case INVALID_ARGUMENT:
                    log.info("Invalid reseller UUID: {}", resellerId);
                    throw new GrpcResponseException("Invalid reseller UUID: " + resellerId, HttpStatus.BAD_REQUEST);

                case NOT_FOUND:
                    log.info("Reseller not found: {}", e.getMessage());
                    throw new GrpcResponseException(e.getMessage(), HttpStatus.NOT_FOUND);

                case INTERNAL:
                    log.info("Internal server error: {}", e.getMessage());
                    throw new GrpcResponseException("Server error occurred while retrieving customer IDs", HttpStatus.INTERNAL_SERVER_ERROR);

                default:
                    log.info("Unexpected gRPC error: {} - {}", statusCode, e.getMessage());
                    throw new GrpcResponseException("Unexpected error occurred: " + e.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
            }
        }
    }
}
