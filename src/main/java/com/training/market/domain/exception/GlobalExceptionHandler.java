package com.training.market.domain.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 400 - Bad Request
     */
    @ExceptionHandler(QuoteRequestException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(
            DomainException ex) {

        ApiErrorResponse response = new ApiErrorResponse(
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * 412 - Bad Request
     */
    @ExceptionHandler(MarketConnectionTrace.class)
    public ResponseEntity<ApiErrorResponse> handlePreconditionFailed(
            DomainException ex) {

        ApiErrorResponse response = new ApiErrorResponse(
                HttpStatus.PRECONDITION_FAILED.getReasonPhrase(),
                HttpStatus.PRECONDITION_FAILED.value(),
                ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.PRECONDITION_FAILED).body(response);
    }

    /**
     * 500 - Internal Server Error
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGenericException(DomainException ex) {

        ApiErrorResponse response = new ApiErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "An unexpected error occurred"
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

}
