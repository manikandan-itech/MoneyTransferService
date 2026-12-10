package com.moneytransferservice.service.impl;

import com.moneytransferservice.client.ExchangeRateProvideClient;
import com.moneytransferservice.entity.Account;
import com.moneytransferservice.entity.Payment;
import com.moneytransferservice.entity.User;
import com.moneytransferservice.exception.AccountNotFoundException;
import com.moneytransferservice.exception.AccountNotHaveBalanceException;
import com.moneytransferservice.exception.PaymentValidationException;
import com.moneytransferservice.model.PaymentDTO;
import com.moneytransferservice.model.PaymentResponseDTO;
import com.moneytransferservice.model.PaymentStatus;
import com.moneytransferservice.repository.AccountRepository;
import com.moneytransferservice.repository.PaymentRepository;
import com.moneytransferservice.service.PaymentService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentServiceImpl implements PaymentService {

    public final int SINGLE_TRANSFER_LIMIT = 1000;
    private final AccountRepository accountRepository;
    private final PaymentRepository paymentRepository;
    private final ExchangeRateProvideClient exchangeRateProvideClient;

    public PaymentServiceImpl(AccountRepository accountRepository, PaymentRepository paymentRepository, ExchangeRateProvideClient exchangeRateProvideClient) {
        this.accountRepository = accountRepository;
        this.paymentRepository = paymentRepository;
        this.exchangeRateProvideClient = exchangeRateProvideClient;
    }


    @Override
    @Transactional
    public PaymentResponseDTO sendMoney(PaymentDTO paymentDTO) {

        Account fromAccount = accountRepository.findByAccountNumber(paymentDTO.fromAccountNumber())
                .orElseThrow(() -> new AccountNotFoundException(String.format("From Account Number %s not found", paymentDTO.fromAccountNumber())));

        Account toAccount = accountRepository.findByAccountNumber(paymentDTO.toAccountNumber())
                .orElseThrow(() -> new AccountNotFoundException(String.format("To Account Number %s not found", paymentDTO.toAccountNumber())));

        checkPaymentDetails(fromAccount, toAccount, paymentDTO.amount());
        checkIfFromAccountHasEnoughBalance(fromAccount, toAccount, paymentDTO.amount());
        double receivedAmount;
        BigDecimal exchangeRate = null;

        if(fromAccount.getAccountCurrency().name().equalsIgnoreCase(toAccount.getAccountCurrency().name())) {
            receivedAmount = paymentDTO.amount();
        } else {
            exchangeRate = exchangeRateProvideClient.fetchExchangeRate(fromAccount.getAccountCurrency(), toAccount.getAccountCurrency());
            receivedAmount = BigDecimal.valueOf(paymentDTO.amount()).multiply(exchangeRate).doubleValue();
        }

        Payment payment = Payment.builder()
                .fromAccount(fromAccount)
                .toAccount(toAccount)
                .amount(receivedAmount)
                .exchangeRate(exchangeRate == null?0:exchangeRate.doubleValue())
                .status(PaymentStatus.SUCCESS)
                .build();

        return performPaymentTransaction(paymentDTO, fromAccount, toAccount, receivedAmount, payment);
    }

    @Override
    @Transactional
    public List<PaymentResponseDTO> getUserTransactionHistory(UUID userID) {
        return paymentRepository.findPaymentsByUserId(userID)
                .stream()
                .map(payment -> PaymentResponseDTO.builder()
                        .transationId(payment.getTransactionId())
                        .amount(payment.getAmount())
                        .fromAccount(payment.getFromAccount().getAccountNumber())
                        .toAccount(payment.getToAccount().getAccountNumber())
                        .exchangeRate(payment.getExchangeRate())
                        .status(payment.getStatus())
                        .createdAt(payment.getCreatedAt())
                        .build())
                .toList();
    }

    private PaymentResponseDTO performPaymentTransaction(PaymentDTO paymentDTO, Account fromAccount, Account toAccount, double receivedAmount, Payment payment) {
        fromAccount.setBalance(fromAccount.getBalance() - paymentDTO.amount());
        toAccount.setBalance(toAccount.getBalance() + receivedAmount);
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);
        var paymentSave = paymentRepository.save(payment);

        return getPaymentResponse(fromAccount, toAccount, receivedAmount, payment, paymentSave);
    }

    private PaymentResponseDTO getPaymentResponse(Account fromAccount, Account toAccount, double receivedAmount, Payment payment, Payment paymentSave) {
        return PaymentResponseDTO.builder()
                .transationId(paymentSave.getTransactionId())
                .amount(receivedAmount)
                .fromAccount(fromAccount.getAccountNumber())
                .toAccount(toAccount.getAccountNumber())
                .exchangeRate(payment.getExchangeRate())
                .status(payment.getStatus())
                .createdAt(paymentSave.getCreatedAt())
                .build();
    }

    private void checkIfFromAccountHasEnoughBalance(Account fromAccount, Account toAccount, double amount) {
        if(fromAccount.getBalance() < amount) {
            saveToPaymentHistory(fromAccount, toAccount, amount, fromAccount.getUser(), PaymentStatus.FAILED, String.format("Account number %s does not have enough money",fromAccount.getAccountNumber()));
            throw new AccountNotHaveBalanceException(String.format("Account number %s does not have enough money",fromAccount.getAccountNumber()));
        }
    }

    private void checkPaymentDetails(Account fromAccount, Account toAccount, double amount) {


        List<String> errors = new ArrayList<>();

        if(!Boolean.TRUE.equals(fromAccount.getIsActive())) {
            errors.add(String.format("From Account %s is not active",fromAccount.getAccountNumber()));
        }

        if(!Boolean.TRUE.equals(toAccount.getIsActive())) {
            errors.add(String.format("To Account %s is not active",toAccount.getAccountNumber()));
        }

        if(fromAccount.getAccountNumber().equals(toAccount.getAccountNumber())){
            errors.add("Payment transfer must be between different accounts");
        }

        if(amount <=0 ){
            errors.add("Payment transfer amount must be greater than zero");
        }

        if(fromAccount.getBalance() < amount) {
            errors.add("Insufficient balance in From Account");
        }

        if(amount > SINGLE_TRANSFER_LIMIT) {
            errors.add("Single transfer limit reached");
        }

        if(isDailyLimitExceeded(fromAccount.getAccountNumber(), amount)) {
            errors.add("Daily transfer limit reached");
        }

        if(fromAccount.getAccountCurrency() != toAccount.getAccountCurrency() && amount >500) {
            errors.add("Cross-currency limit reached");
        }

        if(!errors.isEmpty()){
            saveToPaymentHistory(fromAccount, toAccount, amount, fromAccount.getUser(), PaymentStatus.FAILED, String.format("Payment validation failed : %s", errors));
            throw new PaymentValidationException(errors);
        }

    }

    private boolean isDailyLimitExceeded(String accountNumber, double amount) {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();

        LocalDateTime endOfDay = startOfDay.plusDays(1);

        return paymentRepository.fetchTodayTotal(accountNumber, startOfDay, endOfDay) + amount > 2500;

    }

    private void saveToPaymentHistory(Account fromAccount, Account toAccount, double amount, User user, PaymentStatus status, String remarks) {
        Payment payment = Payment.builder()
                .amount(amount)
                .fromAccount(fromAccount)
                .toAccount(toAccount)
                .status(status)
                .remarks(remarks)
                .build();
        paymentRepository.save(payment);
    }





}
