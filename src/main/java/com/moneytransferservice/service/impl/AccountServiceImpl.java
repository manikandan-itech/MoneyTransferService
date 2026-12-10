package com.moneytransferservice.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.moneytransferservice.exception.AccountAlreadyExistsException;
import com.moneytransferservice.exception.AccountNotFoundException;
import com.moneytransferservice.repository.AccountRepository;
import org.springframework.stereotype.Service;

import com.moneytransferservice.entity.Account;
import com.moneytransferservice.entity.User;
import com.moneytransferservice.model.CreateAccountRequest;
import com.moneytransferservice.service.AccountService;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AccountServiceImpl implements AccountService{
	private final AccountRepository accountRepository;

	@Override
	@Transactional
	public Account createAccount(CreateAccountRequest createAccountRequest) {
		
		if(Boolean.TRUE.equals(accountRepository.existsByAccountNumber(createAccountRequest.accountNumber()))) {
			throw new AccountAlreadyExistsException(String.format("Account Number %s already exists", createAccountRequest.accountNumber()));
		}
		
		Account account = Account.builder()
				            .user(User.builder().userId(createAccountRequest.userId()).build())
				            .accountName(createAccountRequest.accountName())
				            .accountNumber(createAccountRequest.accountNumber())
				            .balance(createAccountRequest.balance())
				            .createdAt(LocalDateTime.now())
				            .updatedAt(LocalDateTime.now())
				            .accountCurrency(createAccountRequest.accountCurrency())
				            .isActive(true)
				            .build();
		
		return accountRepository.save(account);
	}

	@Override
	@Transactional
	public Double getUserAccountBalance(String accountNumber) {
		
		Account account = accountRepository
				                 .findByAccountNumber(accountNumber)
				                 .orElseThrow(() -> new AccountNotFoundException(String.format("Account with account number %s not found", accountNumber)));
		
		return account.getBalance();
	}

	@Override
	@Transactional
	public List<Account> fetchAccountsByUserId(UUID userId) {
		
		return accountRepository.findByUserUserId(userId);
	}

}
