package com.training.market.domain.exception;

import org.springframework.http.HttpStatus;

public class QuoteRequestException extends DomainException {
    public QuoteRequestException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
