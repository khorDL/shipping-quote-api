package com.shippingquote.quote;

/** Thrown when a request cannot become a Quote. The message is shown to the sender. */
public class InvalidQuoteException extends RuntimeException {

    public InvalidQuoteException(String message) {
        super(message);
    }
}
