package com.moneytransferservice.IT;

import com.moneytransferservice.entity.Account;
import com.moneytransferservice.entity.User;
import com.moneytransferservice.model.AccountCurrency;
import com.moneytransferservice.repository.AccountRepository;
import com.moneytransferservice.repository.PaymentRepository;
import com.moneytransferservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class PaymentIntegrationTest {

    private static final String ACC_001 = "ACC001";
    private static final String ACC_002 = "ACC002";

    @Autowired
    MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @BeforeEach
    void setUp(){
        accountRepository.deleteAll();
        userRepository.deleteAll();
        paymentRepository.deleteAll();

        User user1 = getUser("Mani");
        User user2 = getUser("David");

        Account fromAccount = getAccount(ACC_001, 1000D, AccountCurrency.EUR, user1);
        saveAccount(fromAccount);
        Account toAccount = getAccount(ACC_002, 500D, AccountCurrency.USD, user2);
        saveAccount(toAccount);

    }

    @Test
    @DisplayName("Transfer 100 to Account -> Successfully")
    void shouldTransferMoneySuccessfully() throws Exception {

        mockMvc.perform(post("/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferJson(ACC_001, ACC_002, "100")))
                .andExpect(status().isCreated());

    }

    @Test
    @DisplayName("Empty body -> 400")
    void shouldRejectEmptyBody() throws Exception {
        mockMvc.perform(post("/transfer").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        assertNothingChanged();
    }


    @Test
    @DisplayName("Insufficient balance -> 400 and nothing changes")
    void shouldRejectTransferWhenBalanceIsNotEnough() throws Exception {
        perform(transferJson(ACC_001, ACC_002, "5000"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.traceId").value(notNullValue()));

        assertNothingChanged();
    }

    @Test
    @DisplayName("Same account transfer --> 400 Error")
    void shouldRejectTransferWhenSameAccountTransfer() throws Exception {
        perform(transferJson(ACC_001, ACC_001, "5000"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.traceId").value(notNullValue()));

        assertNothingChanged();
    }

    @Test
    @DisplayName("From Account not found --> 404 Error")
    void shouldRejectTransferWhenFromAccountNotFound() throws Exception {
        perform(transferJson("ACC_NOT_FOUND", ACC_001, "5000"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404))
                .andExpect(jsonPath("$.traceId").value(notNullValue()));

        assertNothingChanged();
    }

    @Test
    @DisplayName("Cross currency transfer limit above 500 --> 400 Error")
    void shouldRejectTransferWhenCrossCurrencyExceedsLimit500() throws Exception {
        perform(transferJson(ACC_001, ACC_002, "600"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.traceId").value(notNullValue()));

        assertNothingChanged();
    }

    @Test
    @DisplayName("Missing input -> 404")
    void shouldRejectRequestWithMissingFields() throws Exception {
        perform("{}").andExpect(status().isNotFound());

        assertNothingChanged();
    }


    @Test
    @DisplayName("Transaction history successfull -> 200")
    void shouldReturnHistoryOfTransactionsForUserSuccessfully() throws Exception {

        User user1 = getUser("Mani");

        mockMvc.perform(get("/transfer/{userId}/history", user1.getUserId()))

                .andExpect(status().isOk());

    }

    private void assertNothingChanged() {
        assertThat(balanceOf(ACC_001)).isEqualTo(1000D);
        assertThat(balanceOf(ACC_002)).isEqualTo(500D);
        assertThat(paymentRepository.count()).isZero();
    }

    private double balanceOf(String accountNumber) {
        return accountRepository.findAll().stream()
                .filter(a -> accountNumber.equals(a.getAccountNumber()))
                .findFirst()
                .orElseThrow()
                .getBalance();
    }

    private org.springframework.test.web.servlet.ResultActions perform(String json) throws Exception {
        return mockMvc.perform(post("/transfer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }
    private static String transferJson(String from, String to, String amount) {
        return  """
                {
                   "fromAccountNumber":"%s",
                   "toAccountNumber":"%s",
                   "amount": %s
                }
                """.formatted(from, to, amount);
    }



    private void saveAccount(Account account) {
        accountRepository.save(account);
    }

    private Account getAccount(String accountNumber, double balance, AccountCurrency currency, User user) {
        return Account.builder()
                .accountNumber(accountNumber)
                .accountName("Salary")
                .balance(balance)
                .isActive(Boolean.TRUE)
                .user(user)
                .accountCurrency(currency)
                .build();
    }

    private User getUser(String name) {
        return userRepository.save(User.builder().userName(name).build());
    }
}
