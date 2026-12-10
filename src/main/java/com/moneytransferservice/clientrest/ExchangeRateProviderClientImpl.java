package com.moneytransferservice.clientrest;

import java.math.BigDecimal;

import com.moneytransferservice.entity.Account;
import com.moneytransferservice.exception.ExchangeRateException;
import com.moneytransferservice.model.AccountCurrency;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.moneytransferservice.client.ExchangeRateProvideClient;
import com.moneytransferservice.clientrest.model.ExchangeRateResponse;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@AllArgsConstructor
public class ExchangeRateProviderClientImpl implements ExchangeRateProvideClient{
	
	private static final String EXCHANGE_URL = "https://api.frankfurter.dev/v1/latest";
	private final RestClient restClient;

	@Override
	@CircuitBreaker(
			name = "exchangeRateService",
			fallbackMethod = "fallbackExchangeRate")
	@Retry(name = "exchangeRateService")
	public BigDecimal fetchExchangeRate(AccountCurrency fromAccountCurrency, AccountCurrency toAccountCurrency) {
		
		var exchangeRateResponse = restClient.get()
				                     .uri(EXCHANGE_URL + "?base={base}&symbols={symbols}",
				                    		 fromAccountCurrency.name(),
				                    		 toAccountCurrency.name())
				                     .accept(MediaType.APPLICATION_JSON)
				                     .retrieve()
				                     .body(ExchangeRateResponse.class);
		
		if(null == exchangeRateResponse || exchangeRateResponse.rates().isEmpty()) {
			throw new ExchangeRateException("Exchange rate is not available.");
			
		}
		
		return extractExchangeRate(toAccountCurrency, exchangeRateResponse);
	}
	
	private BigDecimal extractExchangeRate(AccountCurrency toAccountCurrency, ExchangeRateResponse exchangeRateResponse) {
		return exchangeRateResponse.rates().get(toAccountCurrency.name());
	}

	public void fallbackExchangeRate(
			AccountCurrency fromCurrency,
			AccountCurrency toCurrency,
			Exception ex) {
		log.error("Exchange provider unavailable for {} -> {}",fromCurrency, toCurrency, ex);
		throw new ExchangeRateException("External exchange rate service unavailable");

	}

}
