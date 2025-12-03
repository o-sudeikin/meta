package com.telxira.smsportal.meta.core.util;

import com.telxira.smsportal.meta.core.model.WhatsappPriceListMonthlyFee;
import com.telxira.smsportal.meta.expose.ConversationCategory;
import com.telxira.smsportal.meta.expose.WhatsappPriceListData;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class PriceUtil {

    public static BigDecimal findPriceByTypeAndDirection(ConversationCategory messageType, Integer countryCode, List<WhatsappPriceListData> priceList, WhatsappPriceListMonthlyFee monthlyFee) {
        Optional<WhatsappPriceListData> price = priceList.stream()
                .filter(obj -> obj.getBreakout().trim().equals(countryCode.toString()))
                .findFirst();

        if (monthlyFee == null) {
            monthlyFee = checkMonthlyFeeIfNullSetZero();
        }

        return switch (messageType) {
            case MARKETING ->
                    price.isPresent() ? price.get().getMarketing() : monthlyFee.getDefaultMarketingPrice();
            case SERVICE ->
                    price.isPresent() ? price.get().getService() : monthlyFee.getDefaultServicePrice();
            case UTILITY ->
                    price.isPresent() ? price.get().getUtility() : monthlyFee.getDefaultUtilityPrice();
            case AUTHENTICATION ->
                    price.isPresent() ? price.get().getAuthentication() : monthlyFee.getDefaultAuthenticationPrice();
            default -> throw new IllegalArgumentException("Unsupported conversation category: " + messageType);
        };
    }

    private static WhatsappPriceListMonthlyFee checkMonthlyFeeIfNullSetZero() {
        WhatsappPriceListMonthlyFee monthlyFee = new WhatsappPriceListMonthlyFee();
        monthlyFee.setDefaultUtilityPrice(BigDecimal.ZERO);
        monthlyFee.setDefaultAuthenticationPrice(BigDecimal.ZERO);
        monthlyFee.setDefaultMarketingPrice(BigDecimal.ZERO);
        monthlyFee.setDefaultServicePrice(BigDecimal.ZERO);

        return monthlyFee;
    }
}
