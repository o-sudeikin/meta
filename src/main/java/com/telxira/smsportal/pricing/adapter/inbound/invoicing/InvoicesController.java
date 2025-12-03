package com.telxira.smsportal.pricing.adapter.inbound.invoicing;

import com.telxira.smsportal.common.security.MetaAccountSecurityValidator;
import com.telxira.smsportal.common.security.annotations.CheckAccountAccess;
import com.telxira.smsportal.pricing.core.model.invoice.Invoice;
import com.telxira.smsportal.pricing.core.model.invoice.InvoiceStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.nio.ByteBuffer;
import java.util.Map;

@Slf4j
@RestController
@PreAuthorize("hasAnyRole('ADMIN')")
@RequestMapping("/api/invoices/")
@RequiredArgsConstructor
public class InvoicesController {
    private final InvoiceService invoiceService;

    @GetMapping("admin")
    public Mono<Page<Invoice>> getListInvoices(@RequestParam Map<String, String> params, Pageable pageable) {
        return Mono.just(invoiceService.getListInvoices(params, pageable, null));
    }

    @GetMapping("{businessAccountId}")
    @PreAuthorize("hasAnyRole('USER')")
    @CheckAccountAccess(validator = MetaAccountSecurityValidator.class)
    public Mono<Page<Invoice>> getListInvoices(@PathVariable String businessAccountId,
                                               @RequestParam Map<String, String> params, Pageable pageable) {
        return Mono.just(invoiceService.getListInvoices(params, pageable, businessAccountId));
    }

    @GetMapping("resend/{id}")
    public Mono<String> resendInvoice(@PathVariable String id) {
        return invoiceService.resendInvoice(id);
    }

    @PutMapping("{id}/{status}")
    public Mono<Void> editInvoice(@PathVariable String id,
                                  @PathVariable InvoiceStatus status) {
        invoiceService.editInvoice(id, status);
        return Mono.empty();
    }

    @GetMapping("download/{fileType}/{invoiceId}")
    public Mono<ResponseEntity<Flux<ByteBuffer>>> getDownloadFileInvoiceAdmin(@PathVariable String invoiceId,
                                                                              @PathVariable String fileType) {
        return invoiceService.downloadFile(fileType, invoiceId)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasAnyRole('USER')")
    @CheckAccountAccess(validator = MetaAccountSecurityValidator.class)
    @GetMapping("download/{businessAccountId}/{fileType}/{invoiceId}")
    public Mono<ResponseEntity<Flux<ByteBuffer>>> getDownloadFileInvoiceForCustomer(@PathVariable String businessAccountId,
                                                                                    @PathVariable String invoiceId,
                                                                                    @PathVariable String fileType) {
        return invoiceService.downloadFile(fileType, invoiceId)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

}
