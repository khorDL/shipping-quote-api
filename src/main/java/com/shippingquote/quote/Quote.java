package com.shippingquote.quote;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** A stored Quote. The prices are saved as they were calculated. */
@Entity
public class Quote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int chargeableWeightKg;
    private BigDecimal priceBeforeDiscount;
    private BigDecimal discount;
    private BigDecimal finalPrice;

    protected Quote() {
        // needed by JPA
    }

    public Quote(int chargeableWeightKg, BigDecimal priceBeforeDiscount, BigDecimal discount, BigDecimal finalPrice) {
        this.chargeableWeightKg = chargeableWeightKg;
        this.priceBeforeDiscount = priceBeforeDiscount;
        this.discount = discount;
        this.finalPrice = finalPrice;
    }

    public Long getId() {
        return id;
    }

    public int getChargeableWeightKg() {
        return chargeableWeightKg;
    }

    public BigDecimal getPriceBeforeDiscount() {
        return priceBeforeDiscount;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public BigDecimal getFinalPrice() {
        return finalPrice;
    }
}
