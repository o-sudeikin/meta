package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.DictionaryDialCode;
import com.telxira.smsportal.meta.core.require.DictionaryDialCodesRepository;
import com.telxira.smsportal.meta.core.require.WhatsappPriceListRepository;
import com.telxira.smsportal.meta.expose.WhatsappPriceListData;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@RequiredArgsConstructor
@Service
public class PriceListUseCase {

    private final WhatsappPriceListRepository priceListRepository;
    private final DictionaryDialCodesRepository dictionaryDialCodesRepository;

    public List<WhatsappPriceListData> getPriceList(Long tenantId) {
        List<WhatsappPriceListData> priceListDataList = priceListRepository.findByTenantId(tenantId)
                .stream()
                .map(WhatsappPriceListData::from)
                .toList();
        priceListDataList.forEach(t -> {
                    Optional<DictionaryDialCode> byId = dictionaryDialCodesRepository.findByDialCode(t.getBreakout());
                    byId.ifPresent(dictionaryCountryCodes -> t.setCountryName(dictionaryCountryCodes.getName()));
                }
        );
        return priceListDataList;
    }

}
