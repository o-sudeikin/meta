package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.PricingListDto;
import com.telxira.smsportal.pricing.core.model.RetrieveAllPricingByCountryQuery;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class RetrieveAllPricingByCountryUseCase {

    private final PricingRepository pricingRepository;

    public List<PricingListDto> retrieveAllPricingByCountry(RetrieveAllPricingByCountryQuery query) {
        return pricingRepository.findAll(query).stream().map(PricingListDto::from).toList();
    }
}
