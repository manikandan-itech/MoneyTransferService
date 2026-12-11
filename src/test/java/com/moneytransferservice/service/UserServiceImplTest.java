package com.moneytransferservice.service;

import com.moneytransferservice.entity.User;
import com.moneytransferservice.repository.UserRepository;
import com.moneytransferservice.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Should create successfully")
    void shouldCreateUser() {
        User user = User.builder()
                .userId(UUID.randomUUID())
                .userName("manikandan")
                .build();

        when(userRepository.save(any(User.class)))
                .thenReturn(user);

        User result = userService.create("manikandan");

        assertNotNull(result);
        assertEquals("manikandan", result.getUserName());
        verify(userRepository).save(any(User.class));
    }
}
