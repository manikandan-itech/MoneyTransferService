package com.moneytransferservice.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.moneytransferservice.exception.AccountAlreadyExistsException;
import com.moneytransferservice.exception.AccountNotFoundException;
import com.moneytransferservice.exception.UserNotFoundException;
import com.moneytransferservice.repository.AccountRepository;
import com.moneytransferservice.repository.UserRepository;
import org.springframework.stereotype.Service;

import com.moneytransferservice.entity.Account;
import com.moneytransferservice.entity.User;
import com.moneytransferservice.model.AccountRequestDTO;
import com.moneytransferservice.service.AccountService;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AccountServiceImpl implements AccountService{
	private final AccountRepository accountRepository;

	private final UserRepository userRepository;

	@Override
	@Transactional
	public Account createAccount(AccountRequestDTO accountRequestDTO) {
		
		if(Boolean.TRUE.equals(accountRepository.existsByAccountNumber(accountRequestDTO.accountNumber()))) {
			throw new AccountAlreadyExistsException(String.format("Account Number %s already exists", accountRequestDTO.accountNumber()));
		}

		if(userRepository.findById(accountRequestDTO.userId()).isEmpty()){
			throw new UserNotFoundException("User not found");
		}
		
		Account account = Account.builder()
				            .user(User.builder().userId(accountRequestDTO.userId()).build())
				            .accountName(accountRequestDTO.accountName())
				            .accountNumber(accountRequestDTO.accountNumber())
				            .balance(accountRequestDTO.balance())
				            .createdAt(LocalDateTime.now())
				            .updatedAt(LocalDateTime.now())
				            .accountCurrency(accountRequestDTO.accountCurrency())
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
