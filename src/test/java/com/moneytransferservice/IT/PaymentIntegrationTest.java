package com.moneytransferservice.IT;

import com.moneytransferservice.entity.Account;
import com.moneytransferservice.entity.User;
import com.moneytransferservice.model.AccountCurrency;
import com.moneytransferservice.repository.AccountRepository;
import com.moneytransferservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

    @BeforeEach
    void setUp(){
        accountRepository.deleteAll();
        userRepository.deleteAll();

    }

    @Test
    void shouldTransferMoneySuccessfully() throws Exception {

        User user1 = getUser("Mani");
        User user2 = getUser("David");

        Account fromAccount = getAccount(ACC_001, 1000D, AccountCurrency.EUR, user1);
        saveAccount(fromAccount);
        Account toAccount = getAccount(ACC_002, 500D, AccountCurrency.USD, user2);
        saveAccount(toAccount);

        String request = """
                {
                   "fromAccountNumber":"ACC001",
                   "toAccountNumber":"ACC002",
                   "amount": 100
                }
                """;

        mockMvc.perform(post("/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated());


    }


    @Test
    void shouldReturnHistoryOfTransactionsForUserSuccessfully() throws Exception {

        User user1 = getUser("Mani");

        mockMvc.perform(get("/transfer/{userId}/history", user1.getUserId()))

                .andExpect(status().isOk());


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
