package com.telxira.smsportal.meta.outbound.grpc;

import com.telxira.ResellerCustomerRequest;
import com.telxira.ResellerCustomerResponse;
import com.telxira.ResellerPullServiceGrpc;
import com.telxira.smsportal.meta.core.vo.ResellerCustomerInfo;
import com.telxira.smsportal.meta.outbound.exception.GrpcResponseException;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResellerGrpcRepositoryTest {

    @Mock
    private ResellerPullServiceGrpc.ResellerPullServiceBlockingStub blockingStub;

    @InjectMocks
    private ResellerGrpcRepository resellerGrpcRepository;

    @Test
    public void testRetrieveCustomerIdsForReseller_Success() {
        UUID resellerId = UUID.randomUUID();
        UUID customerId1 = UUID.randomUUID();
        UUID customerId2 = UUID.randomUUID();

        ResellerCustomerResponse mockResponse = ResellerCustomerResponse.newBuilder()
                .setIsReseller(true)
                .addCustomerIds(customerId1.toString())
                .addCustomerIds(customerId2.toString())
                .build();

        when(blockingStub.retrieveCustomerIdsForReseller(any(ResellerCustomerRequest.class)))
                .thenReturn(mockResponse);

        ResellerCustomerInfo result = resellerGrpcRepository.retrieveCustomerIdsForReseller(resellerId);

        assertTrue(result.isReseller());
        assertEquals(2, result.customerIds().size());
        assertTrue(result.customerIds().contains(customerId1));
        assertTrue(result.customerIds().contains(customerId2));

        verify(blockingStub).retrieveCustomerIdsForReseller(
                argThat(request -> request.getCustomerResellerUuid().equals(resellerId.toString()))
        );
    }

    @Test
    public void testRetrieveCustomerIdsForReseller_EmptyResponse() {
        UUID resellerId = UUID.randomUUID();

        ResellerCustomerResponse mockResponse = ResellerCustomerResponse.newBuilder()
                .setIsReseller(false)
                .build();

        when(blockingStub.retrieveCustomerIdsForReseller(any()))
                .thenReturn(mockResponse);

        ResellerCustomerInfo result = resellerGrpcRepository.retrieveCustomerIdsForReseller(resellerId);

        assertFalse(result.isReseller());
        assertTrue(result.customerIds().isEmpty());
    }

    @Test
    public void testRetrieveCustomerIdsForReseller_InvalidArgumentError() {
        UUID resellerId = UUID.randomUUID();

        StatusRuntimeException exception = new StatusRuntimeException(
                Status.INVALID_ARGUMENT.withDescription("Invalid UUID format"));

        when(blockingStub.retrieveCustomerIdsForReseller(any()))
                .thenThrow(exception);

        GrpcResponseException thrown = assertThrows(
                GrpcResponseException.class,
                () -> resellerGrpcRepository.retrieveCustomerIdsForReseller(resellerId)
        );

        assertEquals("Invalid reseller UUID: " + resellerId, thrown.getMessage());
    }

    @Test
    public void testRetrieveCustomerIdsForReseller_NotFoundError() {
        UUID resellerId = UUID.randomUUID();
        StatusRuntimeException exception = new StatusRuntimeException(
                Status.NOT_FOUND.withDescription("Reseller not found"));

        when(blockingStub.retrieveCustomerIdsForReseller(any()))
                .thenThrow(exception);

        GrpcResponseException thrown = assertThrows(
                GrpcResponseException.class,
                () -> resellerGrpcRepository.retrieveCustomerIdsForReseller(resellerId)
        );
        assertTrue(thrown.getMessage().contains("Reseller not found"));
    }

    @Test
    public void testRetrieveCustomerIdsForReseller_InternalError() {
        UUID resellerId = UUID.randomUUID();

        StatusRuntimeException exception = new StatusRuntimeException(
                Status.INTERNAL.withDescription("connection failed"));

        when(blockingStub.retrieveCustomerIdsForReseller(any()))
                .thenThrow(exception);

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> resellerGrpcRepository.retrieveCustomerIdsForReseller(resellerId)
        );

        assertTrue(thrown.getMessage().contains("Server error occurred while retrieving customer IDs"));
    }

    @Test
    public void testRetrieveCustomerIdsForReseller_UnexpectedError() {
        UUID resellerId = UUID.randomUUID();
        String errorMessage = "Unexpected error";

        StatusRuntimeException exception = new StatusRuntimeException(
                Status.DEADLINE_EXCEEDED.withDescription(errorMessage));

        when(blockingStub.retrieveCustomerIdsForReseller(any()))
                .thenThrow(exception);

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> resellerGrpcRepository.retrieveCustomerIdsForReseller(resellerId)
        );

        assertEquals("Unexpected error occurred: DEADLINE_EXCEEDED: " + errorMessage, thrown.getMessage());
    }
}
