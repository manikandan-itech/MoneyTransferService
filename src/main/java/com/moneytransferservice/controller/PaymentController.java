package com.moneytransferservice.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.moneytransferservice.model.AccountDTO;
import com.moneytransferservice.model.CreateAccountRequest;
import com.moneytransferservice.model.PaymentDTO;
import com.moneytransferservice.model.PaymentResponseDTO;
import com.moneytransferservice.service.PaymentService;

import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/transfer")
@AllArgsConstructor
public class PaymentController {
	
	private final PaymentService paymentService;
	
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public PaymentResponseDTO sendMoney(@RequestBody PaymentDTO paymentDTO) {
		return paymentService.sendMoney(paymentDTO);
	}
	
	@GetMapping("/{userID}/history")
	@ResponseStatus(HttpStatus.OK)
	public List<PaymentResponseDTO> getUserTransactionHistory(@PathVariable UUID userID) {
		return paymentService.getUserTransactionHistory(userID);
	}

}
