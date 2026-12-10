package com.moneytransferservice.exception;

public class ExchangeRateException extends RuntimeException {

    private String message;

    public ExchangeRateException() {
    }

    public ExchangeRateException(String msg) {
        super(msg);
        this.message = msg;
    }
}