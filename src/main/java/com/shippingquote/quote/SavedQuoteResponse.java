package com.shippingquote.quote;

import java.math.BigDecimal;

/** What the sender receives: the identifier and the price breakdown. */
public record SavedQuoteResponse(
        Long id,
        int chargeableWeightKg,
        BigDecimal priceBeforeDiscount,
        BigDecimal discount,
        BigDecimal finalPrice) {
}
