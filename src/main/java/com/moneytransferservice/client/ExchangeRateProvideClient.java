package com.moneytransferservice.client;

import com.moneytransferservice.model.AccountCurrency;

import java.math.BigDecimal;

public interface ExchangeRateProvideClient {
	
	BigDecimal fetchExchangeRate(AccountCurrency fromAccountCurrency, AccountCurrency toAccountCurrency);

}
