package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.MessageDirection;
import com.telxira.smsportal.meta.core.model.MetaMessageRate;
import com.telxira.smsportal.meta.core.model.MetaPriceList;
import com.telxira.smsportal.meta.core.model.WhatsappPriceListMonthlyFee;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.require.WhatsappPriceListRepository;
import com.telxira.smsportal.meta.outbound.persistence.WhatsappPriceListMonthlyFeeEntityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class RateMetaMessageUseCase {
    private final WhatsappPriceListRepository priceListRepository;
    private final WhatsappPriceListMonthlyFeeEntityRepository monthlyFeeRepository;

    @Transactional
    public void rateMetaMessage(MetaMessage metaMessage) {

        Mono.fromCallable(metaMessage::metaMessageRate)
                .doOnNext(rate -> log.info("Created new rate"))
                .zipWith(getRate(metaMessage))
                .doOnNext(tuple -> {
                    MetaMessageRate rate = tuple.getT1();
                    BigDecimal rateValue = tuple.getT2();
                    rate.setRate(rateValue);
                })
                .subscribeOn(Schedulers.boundedElastic())
                .subscribe();
    }

    private Mono<BigDecimal> getRate(MetaMessage metaMessage) {
        if (metaMessage.direction() == MessageDirection.INCOMING) {
            return Mono.just(BigDecimal.ZERO);
        }

        log.info("Calculating rate");
        var metaTarget = metaMessage.target();
        var tenantId = metaTarget.phoneNumber().account().tenant().getId();

        Mono<List<MetaPriceList>> priceListMono = Mono.fromCallable(() -> priceListRepository.findByTenantId(tenantId)).subscribeOn(Schedulers.boundedElastic());
        Mono<WhatsappPriceListMonthlyFee> monthlyFeeMono = Mono.fromCallable(() -> monthlyFeeRepository.findByTenantId(tenantId)).subscribeOn(Schedulers.boundedElastic());

        return Mono.zip(priceListMono, monthlyFeeMono)
                .map(tuple -> {
                    var pl = tuple.getT1();
                    var mf = tuple.getT2();
                    log.info("Zip of price list and monthly fee");
                    return BigDecimal.valueOf(1L);
                });
    }
}
