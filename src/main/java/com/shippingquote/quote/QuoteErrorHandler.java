package com.shippingquote.quote;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Turns an InvalidQuoteException into 400 Bad Request with a message. */
@RestControllerAdvice
public class QuoteErrorHandler {

    @ExceptionHandler(InvalidQuoteException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> invalidQuote(InvalidQuoteException exception) {
        return Map.of("message", exception.getMessage());
    }

    @ExceptionHandler(QuoteNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> quoteNotFound(QuoteNotFoundException exception) {
        return Map.of("message", exception.getMessage());
    }
}
