package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaAnalyticsException;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.pricing.adapter.inbound.invoicing.InvoiceService;
import com.telxira.smsportal.pricing.core.model.PriceNotFoundException;
import com.telxira.smsportal.pricing.core.model.invoice.InvoiceData;
import com.telxira.smsportal.pricing.core.model.invoice.InvoiceDataMessage;
import com.telxira.smsportal.pricing.core.model.invoice.InvoiceDataType;
import com.telxira.smsportal.pricing.core.service.InvoiceDataExtractor;
import com.telxira.smsportal.pricing.core.service.InvoiceFileGenerator;
import com.telxira.smsportal.pricing.core.service.InvoiceNumberGenerator;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.nio.ByteBuffer;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class InvoiceGenerateUseCase {
    private final RetrieveStatisticForInvoiceUseCase statisticForInvoiceUseCase;
    private final InvoiceDateCalculateUseCase dateCalculateUseCase;
    private final List<InvoiceDataExtractor> dataExtractors;
    private final Map<InvoiceDataType, InvoiceFileGenerator> fileGenerators;
    private final InvoiceService invoiceService;
    private final MetaAccountRepository metaAccountRepository;
    private final InvoiceNumberGenerator invoiceNumberGenerator;

    public void generateInvoice(InvoiceDataMessage invoiceDataMessage) {
        //theoretically there might be multiple meta accounts for the same tenant, but since we have unique constraint on
        //meta_account.tenant_id - only 1 meta_account can be assigned for 1 tenant
        Optional<MetaAccount> metaAccountOpt = metaAccountRepository.findAllByTenantExternalId(invoiceDataMessage.customerUuid()).stream()
                .findFirst();
        if (metaAccountOpt.isEmpty()) {
            log.error("Meta account not found by external id: {}", invoiceDataMessage.customerUuid());
            throw new EntityNotFoundException("Meta account not found by external id: " + invoiceDataMessage.customerUuid());
        }

        final InvoiceDataMessage messageWithDate = enrichWithDate(metaAccountOpt.get().businessAccountId(), invoiceDataMessage);
        String invoiceNumber = invoiceNumberGenerator.getNextInvoiceNumber(messageWithDate.from(), messageWithDate.customerId());
        MetaAccount metaAccount = metaAccountOpt.get();
        statisticForInvoiceUseCase.retrieveStatisticForInvoice(metaAccount, messageWithDate.from(), messageWithDate.to())
                .onErrorMap(e -> {
                    if (e instanceof PriceNotFoundException) {
                        return e;
                    }
                    log.error("Meta analytics exception : {}", e.getMessage());
                    return new MetaAnalyticsException(metaAccount.externalId().toString(), (Exception) e);
                })
                .subscribe(statisticDataPoints -> {
                    List<InvoiceData> invoiceData = dataExtractors.stream()
                            .map(extractor -> extractor.extractInvoiceData(statisticDataPoints,
                                    messageWithDate, invoiceNumber, metaAccount.businessAccountId()))
                            .toList();

                    Map<InvoiceDataType, Flux<ByteBuffer>> contentMap = new HashMap<>();
                    for (InvoiceData data : invoiceData) {
                        InvoiceFileGenerator invoiceFileGenerator = fileGenerators.get(data.getType());
                        Flux<ByteBuffer> fileContent = invoiceFileGenerator.generateInvoiceFile(data);
                        contentMap.put(data.getType(), fileContent);
                    }

                    invoiceService.createInvoice(invoiceDataMessage, metaAccount,
                            invoiceData, invoiceNumber, contentMap);
                });
    }

    private InvoiceDataMessage enrichWithDate(String businessAccountId, InvoiceDataMessage original) {
        LocalDate startDate = dateCalculateUseCase.calculateStartDate(businessAccountId, original);
        LocalDate endDate = dateCalculateUseCase.calculateEndDate(startDate, original);
        return new InvoiceDataMessage(
                original.companyName(), original.companyVatNumber(), original.companyAddressLines(),
                original.companyCityCodeCountyLine(), original.invoiceRounding(), original.customerUuid(), original.customerId(),
                original.customerName(), original.customerVatNumber(), original.customerInfo(),
                original.customerBillingInterval(), original.customerStartDate(), original.customerVatRate(),
                original.customerLanguage(), original.address(), original.postalCode(), original.city(),
                original.region(), original.country(), original.addressDelivery(), original.postalCodeDelivery(),
                original.cityDelivery(), original.regionDelivery(), original.countryDelivery(),
                original.autoAcceptInvoice(), original.customerCurrency(), startDate, endDate,
                original.customerPaymentTerms(), original.footerData(), original.resellerBrandingData()
        );
    }
}
