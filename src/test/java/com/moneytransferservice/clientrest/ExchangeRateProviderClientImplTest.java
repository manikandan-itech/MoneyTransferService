package com.moneytransferservice.clientrest;

import com.moneytransferservice.exception.ExchangeRateException;
import com.moneytransferservice.model.AccountCurrency;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class ExchangeRateProviderClientImplTest {

    @InjectMocks
    private ExchangeRateProviderClientImpl exchangeRateProviderClient;

    @BeforeEach
    void setUp(){
        RestClient restClient = RestClient.builder().build();

        exchangeRateProviderClient = new ExchangeRateProviderClientImpl(restClient);
    }

    @Test
    void shouldFetchExchangeRate() {
        BigDecimal result = exchangeRateProviderClient.fetchExchangeRate(AccountCurrency.EUR, AccountCurrency.USD);

        assertNotNull(result);
    }

    @Test
    void shouldInvokeFallbackWhenApiIsDown() {

        ExchangeRateException exchangeRateException =
                assertThrows(
                        ExchangeRateException.class,
                        () -> exchangeRateProviderClient.fallbackExchangeRate(
                                AccountCurrency.EUR,
                                AccountCurrency.USD,
                                new RuntimeException("API Down")));

        assertEquals("External exchange rate service unavailable", exchangeRateException.getMessage());

    }

    @Test
    void shouldInvokeFallbackWhenTimeoutHappens() {

        assertThrows(
                ExchangeRateException.class,
                () -> exchangeRateProviderClient.fallbackExchangeRate(
                                AccountCurrency.EUR,
                                AccountCurrency.USD,
                                new TimeoutException()));


    }
}
