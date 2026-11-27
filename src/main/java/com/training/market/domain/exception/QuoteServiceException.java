package com.training.market.domain.exception;

import org.springframework.http.HttpStatus;

public class QuoteServiceException extends DomainException {
    public QuoteServiceException(String code) {
        super(code, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
