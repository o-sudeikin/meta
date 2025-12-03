package com.telxira.smsportal.meta.core.util;

import com.telxira.smsportal.meta.expose.ConversationCategory;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Price Util test")
class PriceUtilTest {

    @ParameterizedTest
    @EnumSource(ConversationCategory.class)
    @DisplayName("Not throw NPE if monthlyFee is null")
    void findPriceByTypeAndDirection_NotThrowNullPointerExceptionIfMonthlyFeeNull(ConversationCategory category) {
        try {
            BigDecimal price = PriceUtil.findPriceByTypeAndDirection(
                    category,
                    48,
                    Collections.emptyList(),
                    null
            );
            assertNotNull(price);
        } catch (IllegalArgumentException e) {
            assertTrue(true, "IllegalArgumentException is expected for: " + category);
        }
    }
}
