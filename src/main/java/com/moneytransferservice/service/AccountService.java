package com.moneytransferservice.service;

import java.util.List;
import java.util.UUID;

import com.moneytransferservice.entity.Account;
import com.moneytransferservice.model.AccountRequestDTO;

public interface AccountService {
	
	Account createAccount(AccountRequestDTO accountRequestDTO);
	Double getUserAccountBalance(String accountNumber);
	List<Account> fetchAccountsByUserId(UUID userId);

}
