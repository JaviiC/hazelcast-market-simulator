package com.training.market.domain.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;

public abstract class DomainException extends RuntimeException {

    private static final Logger log = LoggerFactory.getLogger(DomainException.class);

    private final HttpStatus status;

    protected DomainException(String message, HttpStatus status){
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus(){return status;}

}
