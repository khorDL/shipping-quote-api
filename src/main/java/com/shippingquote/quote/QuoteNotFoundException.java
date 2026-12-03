package com.shippingquote.quote;

/** Thrown when no Quote has the requested identifier. */
public class QuoteNotFoundException extends RuntimeException {

    public QuoteNotFoundException(Long id) {
        super("Quote " + id + " does not exist");
    }
}
