package com.training.market.domain.exception;

import org.springframework.http.HttpStatus;

public class MarketConnectionTrace extends DomainException {
    public MarketConnectionTrace(String message) {
        super(message, HttpStatus.PRECONDITION_FAILED);
    }
}
