package com.moneytransferservice.model;

import lombok.Builder;

import java.util.UUID;

@Builder
public record AccountRequestDTO(
		UUID userId,
		String accountName,
		String accountNumber,
		Double balance,
		AccountCurrency accountCurrency
) {

}
