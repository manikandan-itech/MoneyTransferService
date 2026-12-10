package com.moneytransferservice.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.moneytransferservice.entity.Account;
import com.moneytransferservice.model.AccountDTO;
import com.moneytransferservice.model.AccountRequestDTO;
import com.moneytransferservice.service.AccountService;

import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/accounts")
@AllArgsConstructor
public class AccountController {

	private final AccountService accountService;
	
	@PostMapping("/create")
	@ResponseStatus(HttpStatus.CREATED)
	public AccountDTO createAccount(@RequestBody AccountRequestDTO accountRequestDTO) {
		return getAccountDetails(accountService.createAccount(accountRequestDTO));
	}
	
	@GetMapping("/balance")
	public Double getUserAccountBalance(@RequestBody AccountRequestDTO accountRequestDTO) {
		
		return accountService.getUserAccountBalance(accountRequestDTO.accountNumber());
	}
	
	@GetMapping("/{userID}/accounts")
	public List<AccountDTO> fetchAccountsByUserId(@PathVariable UUID userID) {
		return getAccountLists(accountService.fetchAccountsByUserId(userID));
	}
	
	private List<AccountDTO> getAccountLists(List<Account> accounts) {
		return accounts.stream().map( account -> AccountDTO.builder()
				.id(account.getAccountId())
				.userId(account.getUser().getUserId())
				.accountName(account.getAccountName())
				.accountNumber(account.getAccountNumber())
				.accountCurrency(account.getAccountCurrency())
				.balance(account.getBalance())
				.isActive(account.getIsActive())
				.createdAt(account.getCreatedAt())
				.updatedAt(account.getUpdatedAt())
				.build())
			.toList();	
	}

	private AccountDTO getAccountDetails(Account account) {
		return AccountDTO.builder()
				.id(account.getAccountId())
				.userId(account.getUser().getUserId())
				.createdAt(account.getCreatedAt())
				.accountName(account.getAccountName())
				.accountNumber(account.getAccountNumber())
				.accountCurrency(account.getAccountCurrency())
				.balance(account.getBalance())
				.build();
	}

}
