package com.moneytransferservice.service;

import java.util.List;
import java.util.UUID;

import com.moneytransferservice.model.PaymentDTO;
import com.moneytransferservice.model.PaymentResponseDTO;

public interface PaymentService {
	
	PaymentResponseDTO sendMoney(PaymentDTO paymentDTO);
	
	List<PaymentResponseDTO> getUserTransactionHistory(UUID userID);

}
