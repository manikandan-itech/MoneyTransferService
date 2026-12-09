package com.moneytransferservice.clientrest;

import java.math.BigDecimal;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.moneytransferservice.client.AccountCurrency;
import com.moneytransferservice.client.ExchangeRateProvideClient;
import com.moneytransferservice.clientrest.model.ExchangeRateResponse;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@AllArgsConstructor
public class ExchangeRateProviderImpl implements ExchangeRateProvideClient{
	
	private static final String EXCHANGE_URL = "https://api.frankfurther.dev/v1/latest";
	private final RestClient restClient;

	@Override
	public BigDecimal fetchExchangeRate(AccountCurrency fromAccountCurrency, AccountCurrency toAccountCurrency) {
		
		var exchangeRateResponse = restClient.get()
				                     .uri(EXCHANGE_URL + "?base={base}&symbols={symbols}",
				                    		 fromAccountCurrency.name(),
				                    		 toAccountCurrency.name())
				                     .accept(MediaType.APPLICATION_JSON)
				                     .retrive()
				                     .body(ExchangeRateResponse.class);
		
		if(null == exchangeRateResponse || exchangeRateResponse.rates().isEmpty()) {
			throw new ExchangeRateException("Exchange rate is not available.");
			
		}
		
		return extractExchangeRate(toAccountCurrency, exchangeRateResponse);
	}
	
	private BigDecimal extractExchangeRate(AccountCurrency toAccountCurrency, ExchangeRateResponse exchangeRateResponse) {
		return exchangeRateResponse.rates().get(toAccountCurrency.name());
	}

}
