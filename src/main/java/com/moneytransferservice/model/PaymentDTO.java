package com.moneytransferservice.model;

import lombok.Builder;

@Builder
public record PaymentDTO(
		String fromAccountNumber,
		String toAccountNumber,
		Double amount
) {

}
