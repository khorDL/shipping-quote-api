package com.shippingquote.quote;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Component;

/** Turns a request into a price breakdown. */
@Component
public class PriceCalculator {

    public QuoteResponse calculate(QuoteRequest request) {
        if (request.weightKg() == null) {
            throw new InvalidQuoteException("Weight is required");
        }

        if (request.zone() == null) {
            throw new InvalidQuoteException("Zone is required");
        }

        if (request.member() == null) {
            throw new InvalidQuoteException("Member is required");
        }

        if (request.weightKg().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidQuoteException("Weight must be more than 0");
        }

        if (request.weightKg().compareTo(BigDecimal.valueOf(30)) > 0) {
            throw new InvalidQuoteException("Weight must be at most 30");
        }

        BigDecimal chargeableWeight = request.weightKg().setScale(0, RoundingMode.CEILING);

        BigDecimal basePrice = new BigDecimal("8.00");
        BigDecimal pricePerKg = new BigDecimal("2.00");

        // The first kilogram is already included in the base price.
        BigDecimal extraKg = chargeableWeight.subtract(BigDecimal.ONE);
        BigDecimal weightPrice = basePrice.add(extraKg.multiply(pricePerKg));

        BigDecimal zoneFactor = switch (request.zone()) {
            case "A" -> new BigDecimal("1.0");
            case "B" -> new BigDecimal("1.3");
            case "C" -> new BigDecimal("1.6");
            default -> throw new InvalidQuoteException("Zone must be A, B or C");
        };
        BigDecimal totalPrice = weightPrice.multiply(zoneFactor).setScale(2, RoundingMode.HALF_UP);

        BigDecimal discount = new BigDecimal("0.00");
        if (request.member()) {
            discount = totalPrice.multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal finalPrice = totalPrice.subtract(discount);

        return new QuoteResponse(chargeableWeight.intValueExact(), totalPrice, discount, finalPrice);
    }
}
