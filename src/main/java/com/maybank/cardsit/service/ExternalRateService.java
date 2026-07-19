package com.maybank.cardsit.service;

import java.util.Map;

public interface ExternalRateService {

    /**
     * Calls a 3rd-party exchange-rate API for the given base currency.
     */
    Map<String, Object> getExchangeRates(String baseCurrency);
}
