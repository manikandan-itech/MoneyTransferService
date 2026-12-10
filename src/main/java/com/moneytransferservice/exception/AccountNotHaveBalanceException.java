package com.moneytransferservice.exception;

public class AccountNotHaveBalanceException extends RuntimeException {

    private String message;

    public AccountNotHaveBalanceException(){}

    public AccountNotHaveBalanceException(String msg) {
        super(msg);
        this.message = msg;
    }
}
