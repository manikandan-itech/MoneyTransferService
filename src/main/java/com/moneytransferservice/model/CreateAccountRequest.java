package com.moneytransferservice.model;

import lombok.Builder;

import java.util.UUID;

@Builder
public record CreateAccountRequest(
		UUID userId,
		String accountName,
		String accountNumber,
		Double balance,
		AccountCurrency accountCurrency
) {

}
