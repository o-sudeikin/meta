package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.meta.core.service.InvoiceDataService;
import com.telxira.smsportal.meta.expose.InvoiceDataRequest;
import com.telxira.smsportal.meta.expose.invoice.InvoiceData;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.UUID;

@PreAuthorize("hasAnyRole('ADMIN')")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/invoice")
@SecurityRequirement(name = "Bearer Authentication")
@Log4j2
public class InvoiceController {

    private final InvoiceDataService invoiceData;

    @GetMapping("/{externalTenantId}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public Mono<InvoiceData> getInvoiceData(
            @PathVariable UUID externalTenantId,
            @ParameterObject
            InvoiceDataRequest criteria
    ) {
        return invoiceData.getByTenantId(externalTenantId, criteria);
    }
}