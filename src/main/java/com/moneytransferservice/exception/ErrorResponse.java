package com.moneytransferservice.exception;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ErrorResponse {

    private int statusCode;
    private String traceId;
    private String message;
    List<String> errors;
    public ErrorResponse(String msg) {
        super();
        this.message = message;
    }
}
