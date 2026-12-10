package com.moneytransferservice.service;

import java.util.List;
import java.util.UUID;

import com.moneytransferservice.entity.Account;
import com.moneytransferservice.model.CreateAccountRequest;

public interface AccountService {
	
	Account createAccount(CreateAccountRequest createAccountRequest);
	Double getUserAccountBalance(String accountNumber);
	List<Account> fetchAccountsByUserId(UUID userId);

}
