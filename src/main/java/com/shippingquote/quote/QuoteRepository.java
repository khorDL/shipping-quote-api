package com.shippingquote.quote;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring writes the database code for this: save(quote), findById(id), ... */
public interface QuoteRepository extends JpaRepository<Quote, Long> {
}
