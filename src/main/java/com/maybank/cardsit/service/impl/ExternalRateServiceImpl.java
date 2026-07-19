package com.maybank.cardsit.service.impl;

import com.maybank.cardsit.exception.ExternalApiException;
import com.maybank.cardsit.service.ExternalRateService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * Requirement #7: this service performs the "nested call" to a 3rd-party API.
 * Flow: Postman/Client -> CardController -> ExternalRateService -> open.er-api.com
 */
@Service
@RequiredArgsConstructor
public class ExternalRateServiceImpl implements ExternalRateService {

    private static final Logger log = LoggerFactory.getLogger(ExternalRateServiceImpl.class);

    private final RestTemplate restTemplate;

    @Value("${external.api.exchange-rate.base-url}")
    private String baseUrl;

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> getExchangeRates(String baseCurrency) {
        String url = baseUrl + "/" + baseCurrency;
        log.info("Calling 3rd party exchange rate API: {}", url);
        try {
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            if (response == null) {
                throw new ExternalApiException("Empty response from exchange rate provider", null);
            }
            return response;
        } catch (RestClientException ex) {
            log.error("Error calling exchange rate API: {}", ex.getMessage());
            throw new ExternalApiException("Unable to reach exchange rate provider", ex);
        }
    }
}
