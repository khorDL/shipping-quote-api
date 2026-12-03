package com.shippingquote.quote;

import org.springframework.stereotype.Service;

/** Saves and reads Quotes. */
@Service
public class QuoteService {

    private final PriceCalculator calculator;
    private final QuoteRepository repository;

    public QuoteService(PriceCalculator calculator, QuoteRepository repository) {
        this.calculator = calculator;
        this.repository = repository;
    }

    public SavedQuoteResponse create(QuoteRequest request) {
        // TODO ticket 04: calculate the price, save a Quote, return it.
        QuoteResponse result = calculator.calculate(request);
        
        Quote quote = new Quote(result.chargeableWeightKg(), result.priceBeforeDiscount(),result.discount(),result.finalPrice());
        Quote saved = repository.save(quote);
        return new SavedQuoteResponse(saved.getId(),saved.getChargeableWeightKg(),saved.getPriceBeforeDiscount(),saved.getDiscount(),saved.getFinalPrice());
    }

    public SavedQuoteResponse find(Long id) {
        // TODO ticket 04: read the stored Quote. Do not recalculate.
        Quote quote = repository.findById(id)
                .orElseThrow(()-> new QuoteNotFoundException(id));
         return new SavedQuoteResponse(quote.getId(),quote.getChargeableWeightKg(),quote.getPriceBeforeDiscount(),quote.getDiscount(),quote.getFinalPrice());
    }
}
