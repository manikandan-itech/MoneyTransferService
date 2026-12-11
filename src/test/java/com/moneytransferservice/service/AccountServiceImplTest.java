package com.moneytransferservice.service;

import com.moneytransferservice.entity.Account;
import com.moneytransferservice.entity.User;
import com.moneytransferservice.model.AccountCurrency;
import com.moneytransferservice.model.AccountRequestDTO;
import com.moneytransferservice.repository.AccountRepository;
import com.moneytransferservice.service.impl.AccountServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AccountServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountServiceImpl accountService;

    @BeforeEach
    void setUp(){
        accountRepository.deleteAll();
    }

    @Test
    @DisplayName("Should create account successfully")
    void shouldCreateAccount() {

        UUID userId = UUID.randomUUID();

        User user = User.builder()
                .userId(userId)
                .userName("manikandan")
                .build();

        AccountRequestDTO request = AccountRequestDTO.builder()
                .userId(userId)
                .accountName("Salary")
                .accountCurrency(AccountCurrency.EUR)
                .balance(1000D)
                .build();

        Account account = Account.builder().accountNumber("ACC001").build();

        when(accountRepository.save(any(Account.class)))
                .thenReturn(account);

        Account result = accountService.createAccount(request);

        assertEquals("ACC001", result.getAccountNumber());

    }


    @Test
    @DisplayName("Should return balance successfully")
    void shouldReturnBalance() {

        Account account = Account.builder().accountNumber("ACC001").balance(1000D).build();

        when(accountRepository.findByAccountNumber("ACC001"))
                .thenReturn(Optional.of(account));

        Double result = accountService.getUserAccountBalance("ACC001");

        assertEquals(1000D, result);

    }

    @Test
    @DisplayName("fetch account by userId successfully")
    void shouldFetchAccountsByUserId() {

        UUID userId = UUID.randomUUID();

        User user = User.builder().userId(userId).build();

        List<Account> accounts = List.of(
                                     Account.builder()
                                             .accountNumber("ACC001")
                                             .balance(1000D)
                                             .build(),
                                     Account.builder()
                                             .accountNumber("ACC002")
                                             .balance(1000D).build()
                                 );

        when(accountRepository.findByUserUserId(userId)).thenReturn(accounts);

        List<Account> result = accountService.fetchAccountsByUserId(userId);

        assertEquals(2, result.size());


    }

}
