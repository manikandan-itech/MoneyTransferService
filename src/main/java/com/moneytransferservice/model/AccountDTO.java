package com.moneytransferservice.model;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Builder;

@Builder
public record AccountDTO(
		long id,
		UUID userId,
		String accountName,
		String accountNumber,
		AccountCurrency accountCurrency,
		double balance,
		Boolean isActive,
		LocalDateTime createdAt,
		LocalDateTime updatedAt
		
) {

}
