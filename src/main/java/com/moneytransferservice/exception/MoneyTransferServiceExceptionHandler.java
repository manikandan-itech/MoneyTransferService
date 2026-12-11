package com.moneytransferservice.exception;

import org.springframework.http.HttpStatus;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.UUID;

@RestControllerAdvice
public class MoneyTransferServiceExceptionHandler {

    @ExceptionHandler(AccountAlreadyExistsException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public @ResponseBody ErrorResponse handleAccountAlreadyExistsException(AccountAlreadyExistsException e) {
        return ErrorResponse.builder()
                .statusCode(HttpStatus.CONFLICT.value())
                .message(e.getMessage())
                .traceId(UUID.randomUUID().toString())
                .build();
    }

    @ExceptionHandler(AccountNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public @ResponseBody ErrorResponse handleAccountNotFoundException(AccountNotFoundException e) {
        return ErrorResponse.builder()
                .statusCode(HttpStatus.NOT_FOUND.value())
                .message(e.getMessage())
                .traceId(UUID.randomUUID().toString())
                .build();
    }

    @ExceptionHandler(AccountNotHaveBalanceException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public @ResponseBody ErrorResponse handleAccountNotHaveBalanceException(AccountNotHaveBalanceException e) {
        return ErrorResponse.builder()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .message(e.getMessage())
                .traceId(UUID.randomUUID().toString())
                .build();
    }

    @ExceptionHandler(PaymentValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public @ResponseBody ErrorResponse handlePaymentValidationException(PaymentValidationException e) {
        return ErrorResponse.builder()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .message("Money Transfer failed due to following errors:")
                .traceId(UUID.randomUUID().toString())
                .errors(e.getErrors())
                .build();
    }

    @ExceptionHandler(ExchangeRateException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public @ResponseBody ErrorResponse handlePaymentValidationException(ExchangeRateException e) {
        return ErrorResponse.builder()
                .statusCode(HttpStatus.SERVICE_UNAVAILABLE.value())
                .message(e.getMessage())
                .traceId(UUID.randomUUID().toString())
                .build();
    }

    @ExceptionHandler(UserNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public @ResponseBody ErrorResponse handleUserNotFoundException(UserNotFoundException e) {
        return ErrorResponse.builder()
                .statusCode(HttpStatus.NOT_FOUND.value())
                .message(e.getMessage())
                .traceId(UUID.randomUUID().toString())
                .build();
    }



}
