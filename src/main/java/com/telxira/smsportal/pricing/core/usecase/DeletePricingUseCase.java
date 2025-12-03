package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.pricing.core.model.Pricing;
import com.telxira.smsportal.pricing.core.model.PricingNotFoundException;
import com.telxira.smsportal.pricing.core.model.PricingSchedule;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import reactor.core.publisher.Mono;

import javax.security.auth.login.AccountNotFoundException;
import java.time.LocalDate;

@Slf4j
@Service
@Validated
@RequiredArgsConstructor
public class DeletePricingUseCase {

    private final PricingRepository pricingRepository;
    private final MetaAccountRepository metaAccountRepository;

    @Transactional
    public Mono<Void> delete(String businessAccountId, Long id) {
        if (metaAccountRepository.findByBusinessAccountId(businessAccountId).isEmpty()) {
            return Mono.error(new AccountNotFoundException("Account not found"));
        }
        Pricing pricing = getPricing(id);
        deletePricingOrChangeEndDate(pricing);
        return Mono.empty();
    }

    private void deletePricingOrChangeEndDate(Pricing pricing) {
        if (isPriceForFuturePeriod(pricing)) {
            pricingRepository.deleteById(pricing.getId());
            log.warn("Pricing [{}] deleted for business account [{}]",
                    pricing.getId(), pricing.getBusinessAccountId());
        } else if (isPriceCheckActive(pricing)) {
            pricing.setSchedule(new PricingSchedule(pricing.getSchedule().startDate(), LocalDate.now()));
            pricing.setUpdateReason("Updated end time for deleting");
            pricingRepository.save(pricing);
            log.warn("Pricing [{}] changed end date for business account [{}]",
                    pricing.getId(), pricing.getBusinessAccountId());
        }
    }

    private Pricing getPricing(Long id) {
        return pricingRepository.findById(id).orElseThrow(() -> new PricingNotFoundException(id));
    }

    private static boolean isPriceForFuturePeriod(Pricing currentPrice) {
        return currentPrice.getSchedule().startDate().isAfter(LocalDate.now());
    }

    private static boolean isPriceCheckActive(Pricing pricing) {
        LocalDate today = LocalDate.now();
        LocalDate startDate = pricing.getSchedule().startDate();
        LocalDate endDate = pricing.getSchedule().endDate();

        return startDate.equals(today) ||
                (startDate.isBefore(today) && (endDate == null || endDate.isAfter(today)));
    }

}
