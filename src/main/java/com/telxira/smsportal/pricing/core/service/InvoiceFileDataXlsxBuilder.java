package com.telxira.smsportal.pricing.core.service;

import com.telxira.smsportal.pricing.adapter.inbound.invoicing.InvoiceService;
import com.telxira.smsportal.pricing.core.vo.InvoiceFileData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;

import static com.telxira.smsportal.pricing.adapter.inbound.invoicing.InvoiceConstants.EXCEL_SUFFIX;

@Slf4j
@Component
@RequiredArgsConstructor
public class InvoiceFileDataXlsxBuilder extends InvoiceFileDataBuilder {
    private final InvoiceService invoiceService;

    @Override
    public Mono<InvoiceFileData> buildInvoiceFileData(String invoiceId, List<String> fileUrls) {
        final var fileUrl = getFileUrl(fileUrls, EXCEL_SUFFIX);
        return downloadFile(invoiceId)
                .map(content -> {
                    var filename = extractFilename(fileUrl);
                    return new InvoiceFileData(
                            new InvoiceFileData.Metadata(filename, EXCEL_SUFFIX, content.length),
                            content
                    );
                });
    }

    @Override
    protected Mono<byte[]> downloadFile(String invoiceId) {
        return invoiceService.downloadFile(EXCEL_SUFFIX, invoiceId)
                .flatMap(this::extractFileContent);
    }
}
