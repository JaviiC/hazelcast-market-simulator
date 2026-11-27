package com.training.market.domain.exception;

import org.springframework.http.HttpStatus;

public class QuoteTransitionException extends DomainException {

    public QuoteTransitionException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
