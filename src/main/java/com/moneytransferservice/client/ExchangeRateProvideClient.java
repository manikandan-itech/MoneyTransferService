package com.moneytransferservice.client;

import java.math.BigDecimal;

public interface ExchangeRateProvideClient {
	
	BigDecimal fetchExchangeRate(AccountCurrency fromAccountCurrency, AccountCurrency toAccountCurrency);

}
