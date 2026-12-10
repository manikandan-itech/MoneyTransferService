package com.moneytransferservice.service;

import com.moneytransferservice.entity.Account;
import com.moneytransferservice.entity.Payment;
import com.moneytransferservice.exception.PaymentValidationException;
import com.moneytransferservice.model.AccountCurrency;
import com.moneytransferservice.model.PaymentDTO;
import com.moneytransferservice.model.PaymentResponseDTO;
import com.moneytransferservice.repository.AccountRepository;
import com.moneytransferservice.repository.PaymentRepository;
import com.moneytransferservice.service.impl.PaymentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceImplTest {

    private static final String ACC_001 = "ACC001";
    private static final String ACC_002 = "ACC002";

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    @BeforeEach
    void setUp(){
        accountRepository.deleteAll();
    }

    @Test
    void shouldTransferMoney() {
        Account fromAccount = getAccount(ACC_001, 1000D, AccountCurrency.EUR);
        Account toAccount = getAccount(ACC_002, 500D, AccountCurrency.EUR);

        when(accountRepository.findByAccountNumber(ACC_001))
                .thenReturn(Optional.of(fromAccount));

        when(accountRepository.findByAccountNumber(ACC_002))
                .thenReturn(Optional.of(toAccount));

        when(paymentRepository.fetchTodayTotal(anyString(),
                any(LocalDateTime.class),
                any(LocalDateTime.class)))
                .thenReturn(0D);

        when(paymentRepository.save(any(Payment.class)))
                .thenReturn(Payment.builder().transactionId(1L).amount(100D).build());

        PaymentDTO dto = createPaymentDto(ACC_001, ACC_002, 100D);

        PaymentResponseDTO result = paymentService.sendMoney(dto);

        assertNotNull(result);

        assertEquals(900D, fromAccount.getBalance());
        assertEquals(600D, toAccount.getBalance());

    }


    @Test
    void shouldFailWhenDailyLimitExceeded() {
        Account fromAccount = getAccount(ACC_001, 1000D, AccountCurrency.EUR);
        Account toAccount = getAccount(ACC_002, 500D, AccountCurrency.EUR);

        when(accountRepository.findByAccountNumber(ACC_001))
                .thenReturn(Optional.of(fromAccount));

        when(accountRepository.findByAccountNumber(ACC_002))
                .thenReturn(Optional.of(toAccount));

        when(paymentRepository.fetchTodayTotal(anyString(),
                any(LocalDateTime.class),
                any(LocalDateTime.class)))
                .thenReturn(2400D);


        PaymentDTO dto = createPaymentDto(ACC_001, ACC_002, 200D);

        assertThrows(
                PaymentValidationException.class,
                () -> paymentService.sendMoney(dto));


    }


    @Test
    void shouldFailWhenSameAccountTransfer() {
        Account fromAccount = getAccount(ACC_001, 1000D, AccountCurrency.EUR);
        Account toAccount = getAccount(ACC_001, 500D, AccountCurrency.EUR);

        when(accountRepository.findByAccountNumber(ACC_001))
                .thenReturn(Optional.of(fromAccount));

        when(accountRepository.findByAccountNumber(ACC_001))
                .thenReturn(Optional.of(toAccount));

        when(paymentRepository.fetchTodayTotal(anyString(),
                any(LocalDateTime.class),
                any(LocalDateTime.class)))
                .thenReturn(200D);


        PaymentDTO dto = createPaymentDto(ACC_001, ACC_001, 200D);

        assertThrows(
                PaymentValidationException.class,
                () -> paymentService.sendMoney(dto));


    }

    @Test
    void shouldFailWhenNegativeAmount() {
        Account fromAccount = getAccount(ACC_001, 1000D, AccountCurrency.EUR);
        Account toAccount = getAccount(ACC_001, 500D, AccountCurrency.EUR);

        when(accountRepository.findByAccountNumber(ACC_001))
                .thenReturn(Optional.of(fromAccount));

        when(accountRepository.findByAccountNumber(ACC_001))
                .thenReturn(Optional.of(toAccount));

        when(paymentRepository.fetchTodayTotal(anyString(),
                any(LocalDateTime.class),
                any(LocalDateTime.class)))
                .thenReturn(200D);


        PaymentDTO dto = createPaymentDto(ACC_001, ACC_001, -200D);

        assertThrows(
                PaymentValidationException.class,
                () -> paymentService.sendMoney(dto));


    }

    @Test
    void shouldFailWhenInsufficientFund() {
        Account fromAccount = getAccount(ACC_001, 50D, AccountCurrency.EUR);
        Account toAccount = getAccount(ACC_002, 500D, AccountCurrency.EUR);

        when(accountRepository.findByAccountNumber(ACC_001))
                .thenReturn(Optional.of(fromAccount));

        when(accountRepository.findByAccountNumber(ACC_002))
                .thenReturn(Optional.of(toAccount));


        PaymentDTO dto = createPaymentDto(ACC_001, ACC_002, 200D);

        assertThrows(
                PaymentValidationException.class,
                () -> paymentService.sendMoney(dto));


    }

    @Test
    void shouldFailWhenMoreThan1000Transfer() {
        Account fromAccount = getAccount(ACC_001, 1000D, AccountCurrency.EUR);
        Account toAccount = getAccount(ACC_002, 500D, AccountCurrency.EUR);

        when(accountRepository.findByAccountNumber(ACC_001))
                .thenReturn(Optional.of(fromAccount));

        when(accountRepository.findByAccountNumber(ACC_002))
                .thenReturn(Optional.of(toAccount));


        PaymentDTO dto = createPaymentDto(ACC_001, ACC_002, 1200D);

        assertThrows(
                PaymentValidationException.class,
                () -> paymentService.sendMoney(dto));


    }

    @Test
    void shouldFailWhenCrossCurrencyLimit() {
        Account fromAccount = getAccount(ACC_001, 1000D, AccountCurrency.EUR);
        Account toAccount = getAccount(ACC_002, 500D, AccountCurrency.USD);

        when(accountRepository.findByAccountNumber(ACC_001))
                .thenReturn(Optional.of(fromAccount));

        when(accountRepository.findByAccountNumber(ACC_002))
                .thenReturn(Optional.of(toAccount));


        PaymentDTO dto = createPaymentDto(ACC_001, ACC_002, 600D);

        assertThrows(
                PaymentValidationException.class,
                () -> paymentService.sendMoney(dto));


    }




    private Account getAccount(String accountNumber, double balance, AccountCurrency currency) {
        return Account.builder()
                .accountNumber(accountNumber)
                .balance(balance)
                .isActive(Boolean.TRUE)
                .accountCurrency(currency)
                .build();
    }

    private PaymentDTO createPaymentDto(String fromAccountNumber, String toAccountNumber, double amount) {
        return PaymentDTO.builder()
                .fromAccountNumber(fromAccountNumber)
                .toAccountNumber(toAccountNumber)
                .amount(amount)
                .build();
    }

}
