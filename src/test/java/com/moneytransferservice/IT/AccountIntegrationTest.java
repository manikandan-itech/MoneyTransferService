package com.moneytransferservice.IT;

import com.moneytransferservice.entity.User;
import com.moneytransferservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class AccountIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp(){
        userRepository.deleteAll();
    }

    @Test
    void shouldCreateAccount() throws Exception {
        var user = getUser();

        mockMvc.perform(post("/accounts/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                 "userId" : "%s",
                                 "accountName": "Saving",
                                 "accountNumber": "USD005",
                                 "accountCurrency": "USD",
                                 "balance": 1000.0
                                }
                                """.formatted(user.getUserId())))

                .andExpect(status().isCreated());
    }

    private User getUser() {
        return userRepository.save(User.builder().userName("manikandan").build());
    }


}
