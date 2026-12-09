package com.moneytransferservice.model;

import java.time.LocalDateTime;

import lombok.Builder;

@Builder
public record PaymentResponseDTO(
		long transationId,
		double amount,
		String fromAccount,
		String toAccount,
		Double exchangeRate,
		PaymentStatus status,
		LocalDateTime createdAt
) {

}
