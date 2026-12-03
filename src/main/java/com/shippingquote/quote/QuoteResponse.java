package com.shippingquote.quote;

import java.math.BigDecimal;

/** The price breakdown of a Quote. */
public record QuoteResponse(
        int chargeableWeightKg,
        BigDecimal priceBeforeDiscount,
        BigDecimal discount,
        BigDecimal finalPrice) {
}
