package com.telxira.smsportal.meta.core.service;

import com.telxira.smsportal.meta.core.model.DictionaryDialCode;
import com.telxira.smsportal.meta.core.model.MetaPriceList;
import com.telxira.smsportal.meta.core.model.MetaTenant;
import com.telxira.smsportal.meta.core.model.WhatsappPriceListMonthlyFee;
import com.telxira.smsportal.meta.core.model.message.CountedElements;
import com.telxira.smsportal.meta.core.require.DictionaryDialCodesRepository;
import com.telxira.smsportal.meta.core.require.MetaMessageRepository;
import com.telxira.smsportal.meta.core.require.WhatsappPriceListRepository;
import com.telxira.smsportal.meta.core.usecase.InvoiceUseCase;
import com.telxira.smsportal.meta.core.util.PriceUtil;
import com.telxira.smsportal.meta.expose.InvoiceDataRequest;
import com.telxira.smsportal.meta.expose.WhatsappPriceListData;
import com.telxira.smsportal.meta.expose.invoice.InvoiceData;
import com.telxira.smsportal.meta.expose.invoice.InvoiceDetailsData;
import com.telxira.smsportal.meta.outbound.persistence.WhatsappPriceListMonthlyFeeEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class InvoiceDataService {

    public static final String DEFAULT_DESTINATION = "default";

    private final WhatsappPriceListRepository priceListRepository;
    private final MetaMessageRepository messageRepository;
    private final WhatsappPriceListMonthlyFeeEntityRepository monthlyFeeRepository;
    private final DictionaryDialCodesRepository dictionaryDialCodesRepository;
    private final TenantService tenantService;
    private final InvoiceUseCase invoiceUseCase;

    public Mono<InvoiceData> getByTenantId(UUID externalTenantId, InvoiceDataRequest criteria){
        if (!invoiceUseCase.isTenantHasActiveAccount(externalTenantId, criteria)){
            return Mono.justOrEmpty(new InvoiceData());
        } else {
            MetaTenant tenant = tenantService.getByExternalId(externalTenantId);
            WhatsappPriceListMonthlyFee monthlyFee = monthlyFeeRepository.findByTenantId(tenant.getId());
            List<InvoiceDetailsData> invoiceDetailsForExcelDataList = getInvoiceDetailsForExcelDataList(tenant, criteria, monthlyFee);
            return getInvoiceData(invoiceDetailsForExcelDataList, monthlyFee.getFee());
        }
    }

    private List<InvoiceDetailsData> getInvoiceDetailsForExcelDataList(MetaTenant tenant, InvoiceDataRequest criteria, WhatsappPriceListMonthlyFee monthlyFee){
        List<CountedElements> countedElements = messageRepository.countConversationsByTenant(tenant.getExternalId(), criteria);
        List<MetaPriceList> priceList = priceListRepository.findByTenantId(tenant.getId());
        List<WhatsappPriceListData> whatsappPriceListData = convert(priceList);
        List<InvoiceDetailsData> invoiceDetailsForExcelDataList = new ArrayList<>();
        countedElements.forEach(conversationStatistics -> invoiceDetailsForExcelDataList.add(merge(conversationStatistics, whatsappPriceListData, monthlyFee)));
        return invoiceDetailsForExcelDataList;
    }

    private List<WhatsappPriceListData> convert(List<MetaPriceList> priceList){
        return priceList.stream()
                .map(WhatsappPriceListData::from)
                .toList();
    }

    private InvoiceDetailsData merge(CountedElements countedMessages, List<WhatsappPriceListData> priceList, WhatsappPriceListMonthlyFee monthlyFee){
        BigDecimal rate = PriceUtil.findPriceByTypeAndDirection(countedMessages.getCategory(), countedMessages.getCountryCode(), priceList, monthlyFee);
        return InvoiceDetailsData.builder()
                .msgType(countedMessages.getCategory().toString())
                .destination(getDestination(countedMessages.getCountryCode()))
                .rate(rate)
                .msgCount(countedMessages.getCount())
                .income(rate.multiply(BigDecimal.valueOf(countedMessages.getCount())))
                .build();
    }

    private String getDestination(Integer countryCode){
        if (countryCode == null){
            return DEFAULT_DESTINATION;
        }
        Optional<DictionaryDialCode> dictionaryDialCode = dictionaryDialCodesRepository.findByDialCode(String.valueOf(countryCode));
        if(dictionaryDialCode.isEmpty()){
            return DEFAULT_DESTINATION;
        }
        return dictionaryDialCode.get().getName();
    }

    private Mono<InvoiceData> getInvoiceData(List<InvoiceDetailsData> invoiceDetailsForExcelDataList, BigDecimal monthlyFee){
        InvoiceData invoiceData = new InvoiceData();
        invoiceData.setWhatsappMonthlyFee(Objects.requireNonNullElse(monthlyFee, BigDecimal.ZERO));
        invoiceData.setWhatsappInvoiceDetailsForExcelDTOList(invoiceDetailsForExcelDataList);
        return Mono.justOrEmpty(countInvoiceData(invoiceData));
    }

    private InvoiceData countInvoiceData(InvoiceData invoiceData){
        List<InvoiceDetailsData> invoiceDetailsList = invoiceData.getWhatsappInvoiceDetailsForExcelDTOList();
        if (invoiceDetailsList.isEmpty()) {
            invoiceData.setWhatsappConversationSum(0L);
            invoiceData.setWhatsappConversationFee(BigDecimal.ZERO);
            return invoiceData;
        }
        invoiceData.setWhatsappConversationSum(invoiceDetailsList.stream()
                .mapToLong(InvoiceDetailsData::getMsgCount)
                .sum());
        invoiceData.setWhatsappMonthlyFee(invoiceDetailsList.stream()
                .map(InvoiceDetailsData::getIncome)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        return invoiceData;
    }

}
