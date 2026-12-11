package com.moneytransferservice.IT;

import com.moneytransferservice.entity.User;
import com.moneytransferservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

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
    @DisplayName("Should create account successfully")
    void shouldCreateAccount() throws Exception {
        var user = getUser();

        mockMvc.perform(post("/accounts/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferJson(user.getUserId())))

                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("User not found")
    void shouldRejectWhenUserNotFound() throws Exception {
        var user = getUser();

        mockMvc.perform(post("/accounts/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferJson(UUID.randomUUID())))

                .andExpect(status().isNotFound());
    }

    private static String transferJson(UUID userId) {
        return  """
                {
                   "userId" : "%s",
                   "accountName": "Saving",
                   "accountNumber": "USD005",
                   "accountCurrency": "USD",
                   "balance": 1000.0
                }
                """.formatted(userId);
    }

    private User getUser() {
        return userRepository.save(User.builder().userName("manikandan").build());
    }


}
