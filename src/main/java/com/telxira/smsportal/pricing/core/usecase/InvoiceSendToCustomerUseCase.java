package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.pricing.core.model.invoice.Invoice;
import com.telxira.smsportal.pricing.core.port.outbound.InvoiceToCustomerSender;
import com.telxira.smsportal.pricing.core.service.InvoiceFileDataBuilder;
import com.telxira.smsportal.pricing.core.vo.InvoiceDataForCustomer;
import com.telxira.smsportal.pricing.core.vo.InvoiceFileData;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class InvoiceSendToCustomerUseCase {
    private final InvoiceToCustomerSender sender;
    private final MetaAccountRepository metaAccountRepository;
    private final List<InvoiceFileDataBuilder> fileDataBuilders;

    public Mono<Void> prepareAndSendToCustomer(Invoice invoice) {
        Optional<MetaAccount> metaAccountOpt = metaAccountRepository.findByBusinessAccountId(invoice.getBusinessAccountId());
        if (metaAccountOpt.isEmpty()) {
            return Mono.error(EntityNotFoundException::new);
        }

        UUID customerUuid = metaAccountOpt.get().tenant().getExternalId();

        List<Mono<InvoiceFileData>> monoList = fileDataBuilders.stream()
                .map(invoiceFileDataBuilder -> invoiceFileDataBuilder.buildInvoiceFileData(invoice.getInvoiceNumber(),
                        List.of(invoice.getPdfUrl(), invoice.getExcelUrl())))
                .toList();

        return Mono.zip(monoList, objects -> Arrays.stream(objects)
                        .map(obj -> (InvoiceFileData) obj)
                        .collect(Collectors.toList()))
                .flatMap(fileContents -> {
                    InvoiceDataForCustomer invoiceDataForCustomer = new InvoiceDataForCustomer(
                            customerUuid,
                            invoice.getCustomerName(),
                            invoice.getPeriodFrom(),
                            invoice.getPeriodTo(),
                            invoice.getInvoiceNumber(),
                            fileContents
                    );
                    sender.sendInvoiceToCustomer(invoiceDataForCustomer);
                    return Mono.empty();
                });
    }

}
