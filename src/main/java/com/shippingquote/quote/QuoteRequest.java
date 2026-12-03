package com.shippingquote.quote;

import java.math.BigDecimal;

/** What the sender asks for. weightKg is the Actual Weight. */
public record QuoteRequest(BigDecimal weightKg, String zone, Boolean member) {
}
