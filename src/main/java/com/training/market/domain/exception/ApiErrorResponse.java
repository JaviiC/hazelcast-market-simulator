package com.training.market.domain.exception;

public class ApiErrorResponse {

    private String error;
    private int code;
    private String message;

    public ApiErrorResponse(String error, int code, String message) {
        this.error = error;
        this.code = code;
        this.message = message;
    }

    public String getError() {
        return error;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

}
